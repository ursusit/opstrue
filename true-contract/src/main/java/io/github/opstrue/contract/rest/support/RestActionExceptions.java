/*
 * Copyright (c) OpsTrue contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.opstrue.contract.rest.support;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Container for repeated {@link RestActionException} declarations.
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface RestActionExceptions {

    String name() default "";

    RestActionException[] value();
}
