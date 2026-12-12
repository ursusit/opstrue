/*
 * Copyright (c) OpsTrue contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.opstrue.contract.enums;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * The enum model is the part of the old contract layer that carries no serializer or
 * ORM binding: a numeric code for storage, a stable name for the wire, display text for UI.
 */
public class EnumContractTest {

    public enum Level implements CommonEnum {
        INFO(1, "info", "提示"),
        WARN(2, "warn", "警告");

        private final int code;
        private final String name;
        private final String displayText;

        Level(int code, String name, String displayText) {
            this.code = code;
            this.name = name;
            this.displayText = displayText;
        }

        @Override
        public int getCode() {
            return code;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getDisplayText() {
            return displayText;
        }
    }

    @Test
    public void commonEnumExposesCodeNameAndDisplayText() {
        assertEquals(2, Level.WARN.getCode());
        assertEquals("warn", Level.WARN.getName());
        assertEquals("警告", Level.WARN.getDisplayText());
    }

    @Test
    public void lookupByCodeUsesCommonEnumCodeBeforeOrdinal() {
        assertSame(Level.WARN, Enums.ofCode(Level.class, 2));
        assertSame(Level.INFO, Enums.ofValue(1, Level.class));
        assertNull(Enums.ofCode(Level.class, 99));
    }

    @Test
    public void lookupByNameUsesNamedBeforeConstantName() {
        assertSame(Level.INFO, Enums.ofName(Level.class, "info"));
        assertEquals("warn", Enums.getName(Level.WARN));
        assertNull(Enums.ofName(Level.class, null));
    }

    @Test
    public void delegateCarriesAnEnumShapeWithoutDeclaringOne() {
        EnumDelegate delegate = new EnumDelegate(7, "custom", "自定义");
        assertEquals(7, delegate.getCode());
        assertEquals("custom", delegate.getName());
        assertEquals("自定义", delegate.getDisplayText());
        assertTrue(delegate instanceof CommonEnum);
    }
}
