package com.jehiguera.randomnumbergenerator

import java.util.Random

internal enum class CesaTopic(val title: String, val tags: String, val message: String) {
    MOSFET("Amplificador MOSFET", "PUERTA · DRENADOR · FUENTE", "Aquí manda la puerta. La gata vigila que no recorte la señal."),
    BJT("Amplificador BJT", "BASE · COLECTOR · EMISOR", "Una señal pequeña entra por la base. La gata ya está mirando el osciloscopio."),
    LM317("Regulador lineal LM317", "ENTRADA · SALIDA · AJUSTE", "Ajusta la salida y deja margen a la entrada. La gata no se sienta sobre el disipador."),
    TL431("Referencia TL431", "ÁNODO · CÁTODO · REF", "Todo bajo control: el TL431 compara con su referencia y la gata vigila el divisor."),
    BUCK("Convertidor DC/DC Buck", "PWM · BOBINA · SALIDA", "Interruptor rápido, bobina paciente. La gata intenta contar los pulsos."),
    SOLAR("Sistema fotovoltaico", "IRRADIANCIA · POTENCIA · MPPT", "Elige el punto de máxima potencia. La gata ya encontró el punto de máxima siesta."),
    BATTERY("Baterías", "CAPACIDAD · CARGA · AUTONOMÍA", "¿Cuánto dura la batería? La gata lo mide en siestas por carga."),
    OPAMP("Amplificador operacional", "ENTRADA + · ENTRADA − · SALIDA", "Con realimentación negativa, hasta la gata se queda tranquila.")
}

internal data class CesaDraw(val topic: CesaTopic, val remaining: Int)

internal fun drawCesaTopic(remaining: Int, previous: CesaTopic?, rng: Random): CesaDraw {
    val topics = CesaTopic.entries
    val all = (1 shl topics.size) - 1
    val pool = remaining and all
    val seed = if (pool == 0) all else pool
    val candidates = topics.filter { topic ->
        (seed and (1 shl topic.ordinal)) != 0 && (pool != 0 || topic != previous)
    }
    val chosen = candidates[rng.nextInt(candidates.size)]
    return CesaDraw(chosen, seed and (1 shl chosen.ordinal).inv())
}
