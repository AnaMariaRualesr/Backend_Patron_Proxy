package com.proxy.demo.interfaces;

public interface MicroserviceProxy<T> {
    T execute(String operation, Object... params);
}