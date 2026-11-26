package co.plexplay.docente.web;

import java.io.File;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Arranca un Tomcat embebido con la aplicación web del panel docente.
 * Sirve las JSP de {@code src/main/webapp} y registra los servlets anotados
 * con {@code @WebServlet} que están en {@code target/classes}.
 */
public final class ServidorWeb {

    private ServidorWeb() {
    }

    public static void main(String[] args) throws Exception {
        int puerto = Integer.parseInt(System.getenv().getOrDefault("PUERTO", "8080"));

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(puerto);
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.getConnector(); // crea el conector HTTP

        File carpetaWeb = new File("src/main/webapp").getAbsoluteFile();
        Context contexto = tomcat.addWebapp("", carpetaWeb.getAbsolutePath());
        // La aplicación usa el mismo cargador de clases que arrancó el servidor,
        // así encuentra la API de servlets y las librerías del proyecto.
        contexto.setParentClassLoader(ServidorWeb.class.getClassLoader());

        // Monta las clases compiladas como /WEB-INF/classes para que Tomcat
        // descubra los servlets y filtros anotados.
        WebResourceRoot recursos = new StandardRoot(contexto);
        recursos.addPreResources(new DirResourceSet(recursos, "/WEB-INF/classes",
                new File("target/classes").getAbsolutePath(), "/"));
        contexto.setResources(recursos);

        tomcat.start();
        System.out.println("Panel docente listo en http://localhost:" + puerto + "/");
        tomcat.getServer().await();
    }
}
