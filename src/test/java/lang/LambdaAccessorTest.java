package lang;

import org.fz.erwin.lambda.LambdaMetas;
import org.junit.jupiter.api.Test;

import java.util.function.BiConsumer;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LambdaAccessorTest {

    @Test
    void derivesAccessorNamesFromFields() throws NoSuchFieldException {
        Sample sample = new Sample();
        var name = Sample.class.getDeclaredField("name");
        var url = Sample.class.getDeclaredField("URL");
        BiConsumer<Sample, String> setName = LambdaMetas.lambdaSetter(name);
        Function<Sample, String> getName = LambdaMetas.lambdaGetter(name);
        BiConsumer<Sample, String> setURL = LambdaMetas.lambdaSetter(url);
        Function<Sample, String> getURL = LambdaMetas.lambdaGetter(url);

        setName.accept(sample, "Alice");
        setURL.accept(sample, "example");
        assertEquals("Alice", getName.apply(sample));
        assertEquals("example", getURL.apply(sample));
    }

    static final class Sample {
        private String name;
        private String URL;

        String getName() {
            return name;
        }

        void setName(String name) {
            this.name = name;
        }

        String getURL() {
            return URL;
        }

        void setURL(String URL) {
            this.URL = URL;
        }
    }
}
