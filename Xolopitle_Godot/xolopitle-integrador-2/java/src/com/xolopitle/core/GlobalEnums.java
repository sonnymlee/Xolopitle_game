package com.xolopitle.core;

/**
 * Port of GlobalEnums.gd.
 */
public final class GlobalEnums {
    private GlobalEnums() {}

    public enum Bando {
        ENEMIGO,
        ALIADO,
        NEUTRAL
    }

    public enum Estado {
        NO_INICIADA,
        EN_CURSO,
        PAUSADA,
        FINALIZADA
    }

    public enum TipoLocalizacion {
        BASE,
        REFUGIO,
        ZONA_RIESGO,
        OBJETIVO,
        MERCADO
    }

    public enum TipoRecuso {
        DINERO,
        CRIPTO,
        INFLUENCIA,
        ANONIMATO,
        TIEMPO,
        BUSQUEDA
    }
}
