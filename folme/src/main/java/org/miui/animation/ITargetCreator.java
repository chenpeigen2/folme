package org.miui.animation;

public interface ITargetCreator<T> {

    IAnimTarget createTarget(T targetObject);
}
