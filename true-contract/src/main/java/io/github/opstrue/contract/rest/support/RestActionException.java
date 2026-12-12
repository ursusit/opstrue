/*
 * Copyright (c) OpsTrue contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.opstrue.contract.rest.support;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares one exception-to-REST-response mapping on a
 * a {@code RestActionExceptionHandler} bean. Repeatable.
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(RestActionExceptions.class)
public @interface RestActionException {

    Class<? extends Exception> value();

    boolean supportExtends() default false;

    int defaultStatusCode() default 500;

    String defaultErrorCode() default "";

    String defaultErrorMessage() default "";
}
