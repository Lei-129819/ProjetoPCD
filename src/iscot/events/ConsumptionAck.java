package iscot.events;

import java.io.Serializable;

// Enviado por decisores/atuadores ao servidor:
// "acabei de processar o evento que me enviaste"
public class ConsumptionAck implements Serializable {
    private static final long serialVersionUID = 1L;
}