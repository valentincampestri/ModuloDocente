package com.campusconnect.portaldocente.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "portal.docente")
public class PortalDocenteProperties {

    private final Jwt jwt = new Jwt();
    private final ActaRules actaRules = new ActaRules();
    private String timeZone = "America/Argentina/Buenos_Aires";

    public Jwt getJwt() {
        return jwt;
    }

    public ActaRules getActaRules() {
        return actaRules;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public static class Jwt {
        private boolean mockMode = false;
        private String hmacSecret;

        public boolean isMockMode() {
            return mockMode;
        }

        public void setMockMode(boolean mockMode) {
            this.mockMode = mockMode;
        }

        public String getHmacSecret() {
            return hmacSecret;
        }

        public void setHmacSecret(String hmacSecret) {
            this.hmacSecret = hmacSecret;
        }
    }

    public static class ActaRules {
        private int minAsistenciaPromocion = 75;
        private int minNotaPromocion = 7;
        private int minNotaRegular = 4;

        public int getMinAsistenciaPromocion() {
            return minAsistenciaPromocion;
        }

        public void setMinAsistenciaPromocion(int minAsistenciaPromocion) {
            this.minAsistenciaPromocion = minAsistenciaPromocion;
        }

        public int getMinNotaPromocion() {
            return minNotaPromocion;
        }

        public void setMinNotaPromocion(int minNotaPromocion) {
            this.minNotaPromocion = minNotaPromocion;
        }

        public int getMinNotaRegular() {
            return minNotaRegular;
        }

        public void setMinNotaRegular(int minNotaRegular) {
            this.minNotaRegular = minNotaRegular;
        }
    }
}
