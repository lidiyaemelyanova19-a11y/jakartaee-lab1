package ru.ssau.aks.autoservice.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import org.springframework.http.MediaType;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import ru.ssau.aks.autoservice.api.dto.CarList;
import ru.ssau.aks.autoservice.api.dto.OrderList;
import ru.ssau.aks.autoservice.entity.Car;
import ru.ssau.aks.autoservice.entity.RepairOrder;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

/**
 * Конвертер XML-ответов, который добавляет после XML-декларации инструкцию
 * обработки вида {@code <?xml-stylesheet type="text/xsl" href="/xsl/cars.xsl"?>}.
 * Благодаря этому браузер сам применяет XSLT-преобразование XML → HTML.
 *
 * <p>XML сначала сериализуется в строку (это гарантирует кодировку UTF-8 для кириллицы),
 * затем в начало добавляются декларация и инструкция xml-stylesheet.</p>
 */
public class XmlStylesheetHttpMessageConverter extends MappingJackson2XmlHttpMessageConverter {

    public XmlStylesheetHttpMessageConverter(ObjectMapper mapper) {
        super(configure(mapper));
    }

    /** Включает XML-декларацию в начало документа. */
    private static XmlMapper configure(ObjectMapper mapper) {
        XmlMapper xml = mapper instanceof XmlMapper xmlMapper ? xmlMapper : new XmlMapper();
        xml.getFactory().configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
        return xml;
    }

    @Override
    protected void writeInternal(Object object, Type type, HttpOutputMessage outputMessage) throws IOException {
        // Сериализация в строку: кодировка определяется строкой, а не платформой JVM.
        String xml = getObjectMapper().writeValueAsString(object);

        String processingInstruction = "<?xml-stylesheet type=\"text/xsl\" href=\"/xsl/"
                + stylesheetFor(object) + "\"?>";

        String result;
        if (xml.startsWith("<?xml")) {
            // Декларация уже есть — инструкцию ставим сразу после неё.
            int declarationEnd = xml.indexOf("?>", 5);
            result = xml.substring(0, declarationEnd + 2)
                    + processingInstruction
                    + xml.substring(declarationEnd + 2);
        } else {
            result = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                    + processingInstruction + xml;
        }

        outputMessage.getHeaders().setContentType(new MediaType("application", "xml", StandardCharsets.UTF_8));
        outputMessage.getBody().write(result.getBytes(StandardCharsets.UTF_8));
    }

    private String stylesheetFor(Object object) {
        if (object instanceof OrderList || object instanceof RepairOrder) {
            return "orders.xsl";
        }
        if (object instanceof CarList || object instanceof Car) {
            return "cars.xsl";
        }
        return "cars.xsl";
    }
}
