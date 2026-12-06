package tetris.pluginapi;

import tetris.GeneradorFiguras;

/** Contrato estable que permite incorporar generadores sin acoplar el motor a su clase concreta. */
public interface GeneradorPlugin extends GeneradorFiguras {
    String getId();
    String getNombre();
    String getVersion();
}
