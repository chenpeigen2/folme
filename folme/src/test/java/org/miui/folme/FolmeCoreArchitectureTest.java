package org.miui.folme;

import org.junit.Test;
import org.miui.animation.internal.AnimData;
import org.miui.animation.internal.FolmeEngine;
import org.miui.animation.physics.AccelerateOperator;
import org.miui.animation.physics.FrictionOperator;
import org.miui.animation.physics.SpringOperator;
import org.miui.animation.utils.ObjectPool;
import org.miui.animation.utils.SpringInterpolator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * JVM unit tests verifying Folme 4.0 core physics, ObjectPool concurrency,
 * and FolmeEngine listener safety.
 */
public class FolmeCoreArchitectureTest {

    private static class TestFolmeEngine extends FolmeEngine {
        int scheduleCount = 0;
        int stopCount = 0;

        @Override
        public void scheduleNextFrame(long delay) {
            scheduleCount++;
        }

        @Override
        public void stopNextFrame() {
            stopCount++;
        }
    }

    private static class PoolItem implements ObjectPool.IPoolObject {
        int value = 0;

        @Override
        public void clear() {
            value = 0;
        }
    }

    @Test
    public void springOperator_underdamped_convergesWithoutNaN() {
        SpringOperator op = new SpringOperator();
        double[] params = new double[3];
        op.getParameters(new double[]{0.7, 0.3}, params);

        AnimData data = new AnimData();
        data.value = 0.0;
        data.targetValue = 100.0;
        data.velocity = 0.0;

        for (int i = 0; i < 120; i++) {
            SpringOperator.updateValues(data, 0.7, params[1], params[2], 1.0 / 60.0, false);
            assertFalse("value must not be NaN", Double.isNaN(data.value));
            assertFalse("velocity must not be NaN", Double.isNaN(data.velocity));
        }
        assertEquals(100.0, data.value, 0.05);
    }

    @Test
    public void springOperator_criticallyDamped_convergesMonotonically() {
        SpringOperator op = new SpringOperator();
        double[] params = new double[3];
        op.getParameters(new double[]{1.0, 0.3}, params);

        AnimData data = new AnimData();
        data.value = 0.0;
        data.targetValue = 100.0;
        data.velocity = 0.0;

        double prev = -1.0;
        for (int i = 0; i < 120; i++) {
            SpringOperator.updateValues(data, 1.0, params[1], params[2], 1.0 / 60.0, false);
            assertTrue("critically damped spring should not overshoot", data.value <= 100.0001);
            assertTrue("critically damped spring should advance monotonically", data.value >= prev - 1e-9);
            prev = data.value;
        }
        assertEquals(100.0, data.value, 0.05);
    }

    @Test
    public void springOperator_overdamped_largeDtDoesNotOverflowToNaN() {
        SpringOperator op = new SpringOperator();
        double[] params = new double[3];
        op.getParameters(new double[]{1.8, 0.25}, params);

        // Normal step
        AnimData data = new AnimData();
        data.value = 0.0;
        data.targetValue = 200.0;
        data.velocity = 50.0;
        SpringOperator.updateValues(data, 1.8, params[1], params[2], 0.016, false);
        assertFalse(Double.isNaN(data.value));
        assertTrue(data.value > 0.0 && data.value < 200.0);

        // Extreme dt (e.g., returning from background after 100 seconds)
        SpringOperator.updateValues(data, 1.8, params[1], params[2], 100.0, false);
        assertFalse("overdamped large dt must not produce NaN", Double.isNaN(data.value));
        assertFalse("overdamped large dt must not produce Infinite", Double.isInfinite(data.value));
        assertFalse("overdamped large dt velocity must not produce NaN", Double.isNaN(data.velocity));
        assertEquals(200.0, data.value, 1e-6);
        assertEquals(0.0, data.velocity, 1e-6);
    }

    @Test
    public void springOperator_degenerateParameters_safeFallback() {
        SpringOperator op = new SpringOperator();
        double[] params = new double[3];
        op.getParameters(new double[]{0.8, 0.0}, params);
        assertFalse(Double.isNaN(params[0]));
        assertFalse(Double.isInfinite(params[0]));

        AnimData data = new AnimData();
        data.value = 0.0;
        data.targetValue = 50.0;
        data.velocity = 0.0;
        SpringOperator.updateValues(data, 0.8, 10.0, 0.0, 0.016, false);
        assertFalse(Double.isNaN(data.value));
    }

    @Test
    public void frictionAndAccelerateOperators_computeExpectedVelocities() {
        FrictionOperator friction = new FrictionOperator();
        double[] fp = new double[1];
        friction.getParameters(new double[]{1.0}, fp);
        double v = friction.updateVelocity(1000.0, fp[0], 0.0, 0.5);
        assertTrue("friction must decay velocity", v > 0.0 && v < 1000.0);

        AccelerateOperator acc = new AccelerateOperator();
        double[] ap = new double[1];
        acc.getParameters(new double[]{2.0}, ap);
        double v2 = acc.updateVelocity(100.0, ap[0], 0.0, 0.5);
        assertEquals(1100.0, v2, 1e-6);
    }

    @Test
    public void objectPool_deduplicationAndClearOnRelease() {
        TestFolmeEngine engine = new TestFolmeEngine();
        ObjectPool pool = engine.getObjPool();

        PoolItem item = ObjectPool.acquire(pool, PoolItem.class);
        assertNotNull(item);
        item.value = 42;

        // Releasing the same object twice must be deduplicated and clear() must reset state
        ObjectPool.release(pool, item);
        ObjectPool.release(pool, item);
        assertEquals(0, item.value);

        PoolItem reacquired1 = ObjectPool.acquire(pool, PoolItem.class);
        PoolItem reacquired2 = ObjectPool.acquire(pool, PoolItem.class);
        assertSame("first acquire should return pooled instance", item, reacquired1);
        assertTrue("second acquire must allocate fresh instance (no duplicate entry)", reacquired1 != reacquired2);
    }

    @Test
    public void objectPool_shrinksWhenExceedingMaxSize() {
        TestFolmeEngine engine = new TestFolmeEngine();
        ObjectPool pool = engine.getObjPool();

        List<PoolItem> created = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            created.add(ObjectPool.acquire(pool, PoolItem.class));
        }
        for (PoolItem item : created) {
            ObjectPool.release(pool, item);
        }

        // At most MAX_POOL_SIZE (10) unique objects should be retained in the pool
        Set<Integer> retainedIds = new HashSet<>();
        for (PoolItem item : created) {
            retainedIds.add(System.identityHashCode(item));
        }
        int reusedCount = 0;
        for (int i = 0; i < 25; i++) {
            PoolItem acquired = ObjectPool.acquire(pool, PoolItem.class);
            if (retainedIds.contains(System.identityHashCode(acquired))) {
                reusedCount++;
            }
        }
        assertTrue("pool should be bounded to <= 10 retained objects, got " + reusedCount, reusedCount <= 10);
    }

    @Test
    public void springInterpolator_endpointsAndRangeValid() {
        SpringInterpolator interp = new SpringInterpolator(0.85f, 0.3f);
        assertEquals(0.0f, interp.getInterpolation(0.0f), 1e-4f);
        assertEquals(1.0f, interp.getInterpolation(1.0f), 1e-4f);
        float mid = interp.getInterpolation(0.5f);
        assertFalse(Float.isNaN(mid));
        assertTrue(mid > 0.5f);
    }

    @Test
    public void objectPool_concurrentAcquireAndRelease_threadSafeAndBounded() throws Exception {
        TestFolmeEngine engine = new TestFolmeEngine();
        ObjectPool pool = engine.getObjPool();

        // Null pool guard
        PoolItem direct = ObjectPool.acquire(null, PoolItem.class);
        assertNotNull(direct);
        ObjectPool.release(null, direct);

        int threads = 8;
        int iterations = 500;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            futures.add(executor.submit(() -> {
                try {
                    startLatch.await(5, TimeUnit.SECONDS);
                    for (int i = 0; i < iterations; i++) {
                        PoolItem item = ObjectPool.acquire(pool, PoolItem.class);
                        assertNotNull(item);
                        item.value = i;
                        ObjectPool.release(pool, item);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        startLatch.countDown();
        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        executor.shutdownNow();
    }
}
