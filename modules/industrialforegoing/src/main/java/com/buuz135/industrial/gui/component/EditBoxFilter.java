// Written for Industrial Nexus (2026-12).
/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.buuz135.industrial.gui.component;

import net.minecraft.client.gui.components.EditBox;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Takes back what was typed into a box when it is not valid
 */
public final class EditBoxFilter implements Consumer<String> {

    private final EditBox box;
    private final Predicate<String> valid;
    private final Consumer<String> responder;
    private String last;

    private EditBoxFilter(EditBox box, Predicate<String> valid, Consumer<String> responder) {
        this.box = box;
        this.valid = valid;
        this.responder = responder;
        this.last = box.getValue();
    }

    public static EditBoxFilter of(EditBox box, Predicate<String> valid, Consumer<String> responder) {
        return new EditBoxFilter(box, valid, responder);
    }

    @Override
    public void accept(String text) {
        if (text.equals(last)) return;
        if (!valid.test(text)) {
            box.setValue(last);
            return;
        }
        last = text;
        responder.accept(text);
    }
}
