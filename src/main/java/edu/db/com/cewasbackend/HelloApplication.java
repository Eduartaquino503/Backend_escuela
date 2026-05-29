package edu.db.com.cewasbackend;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.HashMap;
import java.util.Map;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import edu.db.com.cewasbackend.config.CorsFilter;

@ApplicationPath("api")
public class HelloApplication extends Application {

    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> props = new HashMap<>();
        
        // CORREGIDO: Concatenamos los proveedores separados por coma.
        // Esto activa MultiPart Y asegura que Jersey escanee y mantenga vivo tu CorsFilter global
        String proveedores = MultiPartFeature.class.getName() + "," + CorsFilter.class.getName();
        
        props.put("jersey.config.server.provider.classnames", proveedores);
        return props;
    }
}