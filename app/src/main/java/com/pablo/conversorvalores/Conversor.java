package com.pablo.conversorvalores;

/**
 * Clase que contiene la lógica de las conversiones.
 * No depende de Android: solo recibe números y devuelve números.
 * Así la parte de cálculo queda separada de la interfaz gráfica (MainActivity).
 */
public class Conversor {

    // Tipos de conversión disponibles
    public static final int MONEDA = 0;
    public static final int TIEMPO = 1;
    public static final int VELOCIDAD = 2;

    // Factores de conversión
    // Tipo de cambio fijo: 1 euro = 1,0884 dólares (consultado el 9 de diciembre de 2026)
    public static final double DOLARES_POR_EURO = 1.0884;
    public static final double MINUTOS_POR_HORA = 60.0;
    // 1 km/h = 1000 m / 3600 s, es decir, hay que dividir entre 3,6 para pasar a m/s
    public static final double FACTOR_KMH_MS = 3.6;

    /**
     * Convierte un valor según el tipo y el sentido indicados.
     *
     * @param valor    número introducido por el usuario
     * @param tipo     MONEDA, TIEMPO o VELOCIDAD
     * @param invertir false: euros→dólares, horas→minutos, km/h→m/s
     *                 true:  dólares→euros, minutos→horas, m/s→km/h
     * @return el valor convertido
     */
    public static double convertir(double valor, int tipo, boolean invertir) {
        switch (tipo) {
            case MONEDA:
                return invertir ? valor / DOLARES_POR_EURO : valor * DOLARES_POR_EURO;
            case TIEMPO:
                return invertir ? valor / MINUTOS_POR_HORA : valor * MINUTOS_POR_HORA;
            case VELOCIDAD:
                return invertir ? valor * FACTOR_KMH_MS : valor / FACTOR_KMH_MS;
            default:
                throw new IllegalArgumentException("Tipo de conversión desconocido: " + tipo);
        }
    }

    /**
     * Comprueba que el texto sea un número positivo con, como mucho,
     * una coma o un punto decimal (por ejemplo: 25, 25,5 o 25.5).
     */
    public static boolean esNumeroValido(String texto) {
        return texto.matches("\\d+([.,]\\d+)?");
    }
}
