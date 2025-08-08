package ar.edu.unlu.nuevoPoker.modelo;

import java.io.Serializable;

public enum Eventos implements Serializable{
    PARTIDA_LISTA,
    PARTIDA_INICIADA,
    REPARTOS,
    TURNO_DESCARTE,
    TURNO_APUESTA,
    RONDA_TERMINADA;
}
