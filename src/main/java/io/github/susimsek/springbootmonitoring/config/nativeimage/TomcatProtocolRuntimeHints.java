package io.github.susimsek.springbootmonitoring.config.nativeimage;

import java.util.List;
import org.apache.coyote.AbstractProtocol;
import org.springframework.aot.hint.ExecutableMode;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;

/** Adds the narrowly scoped reflective method call used when Tomcat starts its connector. */
public class TomcatProtocolRuntimeHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        hints.reflection()
                .registerType(
                        AbstractProtocol.class,
                        typeHint ->
                                typeHint.withMethod(
                                        "setProperty",
                                        List.of(
                                                TypeReference.of(String.class),
                                                TypeReference.of(String.class)),
                                        ExecutableMode.INVOKE));
    }
}
