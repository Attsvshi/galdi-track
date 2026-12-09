package cl.duoc.galditrack.model;

/** Comportamiento de los pedidos que deben conservarse refrigerados. */
public interface RequiereCadenaDeFrio {

    /** @return temperatura máxima de conservación, en grados Celsius. */
    int getTemperaturaMaxima();
}
