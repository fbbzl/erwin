package org.fz.erwin.lambda;

import org.junit.jupiter.api.Test;

import java.lang.invoke.LambdaConversionException;

import static org.junit.jupiter.api.Assertions.*;

class LambdaMetasTest {

    @Test
    void buildsSuppliersAndFunctionsForPrivateConstructors() {
        var defaultConstructor = LambdaMetas.lambdaConstructor(Sample.class);
        var oneArgument = LambdaMetas.lambdaConstructor(Sample.class, String.class);
        var twoArguments = LambdaMetas.lambdaConstructor(Sample.class, String.class, Integer.class);

        assertEquals("default", defaultConstructor.get().getName());
        assertNotSame(defaultConstructor.get(), defaultConstructor.get());
        assertEquals("single", oneArgument.apply("single").getName());
        Sample pair = twoArguments.apply("pair", 3);
        assertEquals("pair", pair.getName());
        assertEquals(3, pair.getCount());
    }

    @Test
    void reportsMissingConstructorSignaturesWithTheirCause() {
        assertInstanceOf(NoSuchMethodException.class, assertThrows(Try.LambdasException.class,
                () -> LambdaMetas.lambdaConstructor(NoDefaultConstructor.class)).getCause());
        assertInstanceOf(NoSuchMethodException.class, assertThrows(Try.LambdasException.class,
                () -> LambdaMetas.lambdaConstructor(Sample.class, Object.class)).getCause());
        assertInstanceOf(NoSuchMethodException.class, assertThrows(Try.LambdasException.class,
                () -> LambdaMetas.lambdaConstructor(Sample.class, String.class, Long.class)).getCause());
    }

    @Test
    void reportsWhenTheMetafactoryCannotAdaptAPrimitiveParameter() {
        assertInstanceOf(LambdaConversionException.class, assertThrows(Try.LambdasException.class,
                () -> LambdaMetas.lambdaConstructor(PrimitiveConstructor.class, String.class, int.class)).getCause());
    }

    @Test
    void fieldAccessorsSupportNamesWithBothLowercaseAndUppercaseInitials() throws NoSuchFieldException {
        Sample sample = new Sample();
        var name = Sample.class.getDeclaredField("name");
        LambdaMetas.<Sample, String>lambdaSetter(name).accept(sample, "updated");
        assertEquals("updated", LambdaMetas.<Sample, String>lambdaGetter(name).apply(sample));

        var url = Sample.class.getDeclaredField("URL");
        LambdaMetas.<Sample, String>lambdaSetter(url).accept(sample, "docs");
        assertEquals("docs", LambdaMetas.<Sample, String>lambdaGetter(url).apply(sample));
    }

    @Test
    void reportsMissingAccessorMethodsWithTheirCause() {
        assertInstanceOf(NoSuchMethodException.class, assertThrows(IllegalArgumentException.class,
                () -> LambdaMetas.lambdaGetter(Sample.class, String.class, "missing")).getCause());
        assertInstanceOf(NoSuchMethodException.class, assertThrows(IllegalArgumentException.class,
                () -> LambdaMetas.lambdaSetter(Sample.class, String.class, "missing")).getCause());
    }

    private static final class NoDefaultConstructor {
        private NoDefaultConstructor(String value) {
        }
    }

    private static final class Sample {
        private String name;
        private String URL;
        private final int count;

        private Sample() {
            this("default");
        }

        private Sample(String name) {
            this(name, 0);
        }

        private Sample(String name, Integer count) {
            this.name = name;
            this.count = count;
        }

        private String getName() {
            return name;
        }

        private void setName(String name) {
            this.name = name;
        }

        private String getURL() {
            return URL;
        }

        private void setURL(String URL) {
            this.URL = URL;
        }

        private int getCount() {
            return count;
        }
    }

    private record PrimitiveConstructor(String name, int count) {
    }
}
