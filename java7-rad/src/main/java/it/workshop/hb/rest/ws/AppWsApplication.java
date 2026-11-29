package it.workshop.hb.rest.ws;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * Applicazione JAX-RS del modulo mobile (contesto {@code /appws}): i servizi sono sotto {@code /rest}.
 */
@ApplicationPath("rest")
public class AppWsApplication extends Application {
}
