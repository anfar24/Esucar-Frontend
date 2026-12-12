package cl.duoc.tutorvirtual.data.contenido

import cl.duoc.tutorvirtual.data.model.Asignatura

/*
 * Contenido académico de cada apartado, disponible sin conexión.
 * Las preguntas frecuentes vienen de la "Guía metodológica - Preguntas frecuentes por capítulo" de ESUCAR
 * y la bibliografía, de los programas oficiales de Trabajo de Título I y II.
 * ARCHIVO GENERADO: para cambiar textos, editar aquí directamente.
 */

data class PreguntaFrecuente(val pregunta: String, val respuesta: String)

data class Referencia(val citaApa: String, val paraQue: String, val url: String? = null)

data class Apartado(
    val id: String,
    val titulo: String,
    val indicaciones: List<String>,
    val preguntasFrecuentes: List<PreguntaFrecuente>,
    val bibliografia: List<Referencia>
)

object ContenidoAcademico {

    /** Apartados que se revisan en cada asignatura, en orden. */
    fun apartados(asignatura: Asignatura): List<Apartado> = when (asignatura) {
        Asignatura.TRABAJO_ANTEPROYECTO -> anteproyecto
        Asignatura.TRABAJO_TITULO_I -> tituloUno
        Asignatura.TRABAJO_TITULO_II -> tituloDos
    }

    fun buscar(asignatura: Asignatura, apartadoId: String): Apartado? =
        apartados(asignatura).firstOrNull { it.id == apartadoId }

    /** Lista de verificación de la guía, para revisar antes de entregar. */
    val listaVerificacion: List<String> = listOf(

        "La pregunta de investigación, el objetivo general y el título dicen lo mismo.",
        "Cada objetivo específico tiene su apartado en el análisis y su conclusión.",
        "Los verbos de los objetivos coinciden con el alcance y el diseño declarados.",
        "Cada variable o categoría está definida en el marco teórico y operacionalizada en la metodología.",
        "El instrumento está validado y su confiabilidad o rigor están informados.",
        "Los resguardos éticos están descritos y los consentimientos están en anexos.",
        "Las tablas y figuras están numeradas, tituladas y comentadas en el texto.",
        "La discusión compara los hallazgos con los antecedentes del marco teórico.",
        "Las conclusiones no presentan datos nuevos y declaran limitaciones.",
        "Todas las citas del texto están en las referencias y viceversa, en la misma norma.",
        "El documento pasó por el software antiplagio y una revisión de ortografía.",
        "El formato (márgenes, fuente, interlineado, portada, índices) cumple la pauta de la carrera."
    )

    private val anteproyecto = listOf(
        Apartado(
            id = "ap_problema",
            titulo = "Planteamiento del problema",
            indicaciones = listOf(
                "Parte de lo general a lo específico: contexto, evidencia del problema y vacío de conocimiento.",
                "Delimita el problema a un lugar, un período y una población concretos de tu servicio.",
                "Respalda con datos o fuentes que el problema existe; no basta con tu opinión.",
                "Termina el apartado conduciendo a la pregunta de investigación."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué es el planteamiento del problema?", "Es la exposición argumentada de una situación que requiere ser conocida o explicada. Va de lo general a lo específico: contexto, evidencia del problema, vacío de conocimiento y pregunta de investigación."),
                PreguntaFrecuente("¿Qué apartados lleva normalmente?", "Antecedentes o contextualización, descripción del problema, pregunta(s) de investigación, objetivos (general y específicos), justificación, delimitación y, según el enfoque, hipótesis o supuestos. Revisa el orden exacto en la pauta de tu carrera."),
                PreguntaFrecuente("¿Cuál es la diferencia entre un tema y un problema?", "Un tema es un área amplia (accidentes de tránsito). Un problema es una situación concreta, en un lugar, tiempo y población, que se desconoce o no se explica bien (no se sabe cómo se relaciona el consumo de alcohol con la ocurrencia de los accidentes de tránsito en la ciudad de Antofagasta)."),
                PreguntaFrecuente("¿Cómo sé si mi problema es investigable?", "Debe poder estudiarse con datos que realmente puedes obtener, en el tiempo disponible, con recursos a tu alcance y sin conflictos éticos. Si no puedes imaginar qué dato respondería la pregunta, aún no es investigable."),
                PreguntaFrecuente("¿Qué debo incluir en los antecedentes?", "Cifras, estudios previos, normativa o hechos que muestren que el problema existe y es relevante. Usa fuentes recientes (idealmente de los últimos 5 a 10 años) y avanza del contexto internacional o nacional al local."),
                PreguntaFrecuente("¿Cómo demuestro que el problema existe y no es solo una opinión mía?", "Con evidencia citada: estadísticas oficiales, informes, investigaciones previas o diagnósticos institucionales. Cada afirmación importante debe tener una referencia."),
                PreguntaFrecuente("¿Qué es el vacío de conocimiento y cómo lo identifico?", "Es lo que la literatura aún no responde: un contexto no estudiado, una población distinta, resultados contradictorios o un enfoque no aplicado. Se identifica revisando estudios previos y anotando qué recomiendan investigar a futuro."),
                PreguntaFrecuente("¿Debo mencionar causas y consecuencias del problema?", "Sí, brevemente. Un árbol de problemas (causas abajo, problema central, efectos arriba) ayuda a ordenarlas y a decidir qué parte abordarás."),
                PreguntaFrecuente("¿Qué extensión debe tener la descripción del problema?", "Depende de la pauta y de las condiciones de formato que disponga la casa de estudios, pero suele ocupar entre 3 y 6 páginas. Importa más que cada párrafo conduzca a la pregunta que la cantidad de páginas.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Cómo plantear un problema investigable y sus elementos"),
                Referencia("Batthyány, K., & Cabrera, M. (Coords.). (2011). Metodología de la investigación en ciencias sociales: Apuntes para un curso inicial. Universidad de la República.", "Del tema al problema: ejemplos para un curso inicial", "https://www.colibri.udelar.edu.uy/jspui/bitstream/20.500.12008/26551/1/Metodologia%20de%20la%20investigaci%c3%b3n%20en%20CCSS_Batthyany_Cabrera.pdf")
            )
        ),
        Apartado(
            id = "ap_pregunta",
            titulo = "Pregunta de investigación",
            indicaciones = listOf(
                "Redáctala entre signos de interrogación, clara y respondible con datos.",
                "Incluye qué se estudia, en quiénes, dónde y cuándo.",
                "Evita preguntas que se respondan con sí o no, o que ya tengan respuesta conocida.",
                "Debe decir lo mismo que el título y el objetivo general."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo formulo una buena pregunta de investigación?", "Incluye qué se estudia (variables o fenómeno), en quiénes (población), dónde (contexto) y cuándo (período). Ejemplo: ¿Qué relación existe entre el consumo de alcohol y la ocurrencia de accidentes de tránsito en la Zona de Carabineros Antofagasta durante los años 2020 al 2026?"),
                PreguntaFrecuente("¿Puedo tener más de una pregunta?", "Sí: una pregunta general y preguntas específicas o secundarias. Las específicas suelen corresponder una a una con los objetivos específicos."),
                PreguntaFrecuente("¿Qué errores son comunes en la pregunta?", "Preguntas de sí o no, demasiado amplias, que ya tienen respuesta conocida, que contienen juicios de valor (¿por qué es malo…?) o que no se pueden responder con datos.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Formulación de preguntas de investigación según el enfoque"),
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "Preguntas de investigación en un estudio de caso")
            )
        ),
        Apartado(
            id = "ap_objetivos",
            titulo = "Objetivos",
            indicaciones = listOf(
                "Escribe un objetivo general que responda la pregunta de investigación.",
                "Agrega entre 3 y 5 objetivos específicos: los pasos para lograr el general.",
                "Empieza cada objetivo con un verbo en infinitivo verificable (analizar, describir, determinar).",
                "Evita verbos como conocer, entender, mejorar o implementar."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo redacto el objetivo general?", "Con una fórmula que debe considerar verbo en infinitivo (que exprese el logro final del estudio, alineado con la pregunta general, ejemplo: Analizar, Determinar, Describir, Comprender, Evaluar. Debe ser uno solo); el objeto de estudio (es fenómeno que se estudia, por ejemplo: el consumo de alcohol como causa de los accidentes de tránsito); unidad de análisis (sujetos que serán el foco de estudio, pudiendo ser documentos, personas o grupos); delimitación de espacio (que es el territorio en que se circunscribe el estudio. Ejemplo: comuna, región, un sector poblacional, macrozona, entre otros) y delimitación de tiempo (que es el período en el que se aborda el estudio, pudiendo ser de un período extenso o específico. Ejemplo: del 2020 al 2026; durante el año 2025, primer semestre del año 2026, los último 10 años, entre otros)"),
                PreguntaFrecuente("¿Cuántos objetivos específicos necesito y cómo se relacionan con el general?", "Habitualmente entre 3 y 5 por objetivo general. Son los pasos que, sumados, permiten cumplir el general. Si los cumples todos, el general queda logrado."),
                PreguntaFrecuente("¿Qué verbos evito en los objetivos?", "Verbos de acción operativa o no verificables: conocer, entender, aplicar una encuesta, realizar entrevistas, mejorar, implementar (salvo que la tesis sea de intervención como investigación - acción o sea un proyecto). Aplicar una encuesta es una actividad, no un objetivo. Las etapas del proceso tampoco son objetivos (ejemplo: analizar los resultados o recoger información)"),
                PreguntaFrecuente("¿El nivel del verbo debe coincidir con el alcance del estudio?", "Sí. Describir o identificar corresponde a un alcance descriptivo; relacionar o determinar la asociación, a uno correlacional; explicar o determinar el efecto, a uno explicativo; comprender o interpretar, a estudios cualitativos. Debe haber una correspondencia pertinente entre el verbo y el alcance del estudio.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Redacción de objetivos y su relación con el alcance del estudio")
            )
        ),
        Apartado(
            id = "ap_justificacion",
            titulo = "Justificación y viabilidad",
            indicaciones = listOf(
                "Explica por qué vale la pena investigar el problema y para quién es útil.",
                "Usa criterios como conveniencia, relevancia institucional, valor práctico y aporte al conocimiento.",
                "Indica que el estudio es viable: tiempo, acceso a datos y recursos disponibles."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué criterios uso para justificar?", "Conveniencia (para qué sirve), relevancia social (a quién beneficia), implicancias prácticas (qué problema ayuda a resolver), valor teórico (qué aporta al conocimiento) y utilidad metodológica (si crea o valida un instrumento)."),
                PreguntaFrecuente("¿En qué se diferencia la justificación de los antecedentes?", "Los antecedentes muestran que el problema existe; la justificación explica por qué vale la pena estudiarlo y quién se beneficia con los resultados."),
                PreguntaFrecuente("¿Debo explicar la viabilidad?", "Sí, este aspecto es altamente relevante dado que es un criterio para saber si será posible concretar el proceso: se mide analizando el acceso a la población, permisos institucionales, tiempo de recolección v/s tiempo asignado por el calendario académico, recursos de todo tipo (logístico, institucionales, humanos, tecnológicos) y competencias del investigador (nivel de experticia v/s complejidad del estudio)")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Criterios para justificar una investigación"),
                Referencia("Quintero, V. L., Palet, D., Ávila, J. E., Olivares, D., & Olivares, S. L. (2017). Desarrollo del pensamiento crítico mediante la aplicación del aprendizaje basado en problemas. Psicología Escolar e Educacional, 21(1), 65–77.", "Pensamiento crítico al argumentar la relevancia de un problema", "https://www.redalyc.org/pdf/2823/282351997008.pdf")
            )
        ),
        Apartado(
            id = "ap_delimitacion",
            titulo = "Delimitación, hipótesis y supuestos",
            indicaciones = listOf(
                "Señala los límites del estudio: espacio, tiempo, población y temas que quedan fuera.",
                "Distingue delimitación (lo que decides abarcar) de limitaciones (lo que no puedes controlar).",
                "Si tu enfoque es cuantitativo, formula hipótesis; si es cualitativo, supuestos."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué es la delimitación?", "Los límites del estudio: espacial (dónde), temporal (cuándo), poblacional (quiénes) y temática (qué aspectos sí y cuáles no se abordan)."),
                PreguntaFrecuente("¿Delimitación y limitaciones son lo mismo?", "No. La delimitación es una decisión tuya sobre el alcance; las limitaciones son restricciones que afectan los resultados (muestra pequeña, acceso parcial) y suelen tratarse en metodología o conclusiones."),
                PreguntaFrecuente("¿La investigación necesita hipótesis?", "Las necesitan los estudios cuantitativos correlacionales, explicativos o experimentales. Los descriptivos pueden no tenerlas y los cualitativos no las formulan al inicio; en su lugar usan supuestos o preguntas directrices."),
                PreguntaFrecuente("¿Cómo redacto una hipótesis?", "Como una afirmación verificable que relaciona variables. Ejemplo: “A mayor consumo de alcohol mayor probabilidad de generar accidente de tránsito”. Se acompaña de su hipótesis nula cuando se hará prueba estadística.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Hipótesis: tipos y formulación"),
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "El caso y sus límites")
            )
        ),
        Apartado(
            id = "ap_marco",
            titulo = "Marco teórico inicial",
            indicaciones = listOf(
                "Busca fuentes confiables y recientes sobre tu tema (artículos, libros, informes oficiales).",
                "Organiza la lectura por conceptos clave, no por autor.",
                "Propón los conceptos y teorías que sostendrán tu trabajo."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Para qué sirve el marco teórico?", "Para situar el problema en el conocimiento existente, evitar repetir estudios, orientar la metodología, entregar los conceptos que se operacionalizarán y ofrecer un referente para interpretar los resultados."),
                PreguntaFrecuente("¿Qué partes suele tener?", "Antecedentes investigativos o estado del arte (qué existe acerca del tema ya en la comunidad científica), bases teóricas (teorías y enfoques con sus respectivos postulados, autores, explicación de su uso), marco conceptual (definiciones clave) y, si corresponde, marco legal o normativo y marco contextual o institucional."),
                PreguntaFrecuente("¿Cómo organizo los capítulos internos?", "Por variables o categorías del estudio, no por autores. Un esquema útil: un apartado por cada variable o dimensión, y un apartado final sobre la relación entre ellas. Considerar como subtítulos para organizar de mejor forma el capítulo. (Ejemplo: marco referencial, marco teórico y marco conceptual)."),
                PreguntaFrecuente("¿Qué diferencia hay entre marco teórico, conceptual, referencial y estado del arte?", "El marco teórico expone teorías que explican el fenómeno; el conceptual define los términos clave; el referencial es un nombre amplio que agrupa todo lo anterior; el estado del arte resume lo que se ha investigado recientemente sobre el tema. Usa la nomenclatura de tu pauta."),
                PreguntaFrecuente("¿Dónde busco fuentes confiables?", "Bases académicas como Scopus, Web of Science, SciELO, Redalyc, Dialnet, ERIC o PubMed según el área, Google Académico, repositorios de tesis (por ejemplo, el repositorio de la propia casa de estudios), normativa oficial de la institución (reglamentos, circulares, protocolos, órdenes generales, manuales, instructivos, entre otros), normativa legal (leyes, decretos, decretos con fuerza de ley, carta fundamental, tratados internacionales, etc.) y organismos oficiales (INE, ministerios, OCDE, CEPAL, UNESCO, ONU, UNICEF, OMS, FLACSO, OIT, etc.)."),
                PreguntaFrecuente("¿Qué fuentes evito?", "Páginas sin autoría, blogs, Wikipedia como fuente final, monografías de sitios comerciales y textos sin fecha. Pueden orientar la búsqueda, pero no se citan como sustento."),
                PreguntaFrecuente("¿Qué tan recientes deben ser las fuentes?", "Para el estado del arte, preferentemente de los últimos 5 a 10 años. Las teorías clásicas pueden ser antiguas, pero conviene acompañarlas de autores actuales que las apliquen."),
                PreguntaFrecuente("¿Cuántas referencias necesito?", "No hay un número universal; en tesis de pregrado es común (pero no excluyente) entre 30 y 60. Importa más su pertinencia y calidad que la cantidad. Revisa si tu escuela exige un mínimo."),
                PreguntaFrecuente("¿Cómo organizo lo que leo?", "Con una matriz bibliográfica (autor, año, objetivo, metodología, resultados, aporte a mi trabajo de título) y un gestor de referencias como Zotero o Mendeley, que también genera las citas.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Revisión de la literatura y construcción del marco teórico"),
                Referencia("Batthyány, K., & Cabrera, M. (Coords.). (2011). Metodología de la investigación en ciencias sociales: Apuntes para un curso inicial. Universidad de la República.", "Búsqueda y uso de antecedentes", "https://www.colibri.udelar.edu.uy/jspui/bitstream/20.500.12008/26551/1/Metodologia%20de%20la%20investigaci%c3%b3n%20en%20CCSS_Batthyany_Cabrera.pdf")
            )
        ),
        Apartado(
            id = "ap_metodo",
            titulo = "Metodología propuesta",
            indicaciones = listOf(
                "Declara el enfoque (cuantitativo, cualitativo o mixto) y explica por qué.",
                "Indica el alcance y el diseño; en ESUCAR se privilegia el estudio de caso.",
                "Describe quiénes participarán o qué documentos analizarás y cómo los seleccionarás."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué enfoque elijo: cuantitativo, cualitativo o mixto?", "Cuantitativo si quieres medir, comparar o relacionar variables con datos numéricos. Cualitativo si buscas comprender significados, experiencias o procesos desde la perspectiva de los participantes. Mixto si necesitas ambas miradas y puedes integrarlas."),
                PreguntaFrecuente("¿Qué es el paradigma y debo declararlo?", "Es la postura sobre cómo se conoce la realidad: positivista o pospositivista (cuantitativo), interpretativo o constructivista (cualitativo), sociocrítico (investigación-acción) o pragmático (mixto). Muchas pautas lo piden; decláralo en un párrafo justificando su selección en relación al tema y el propósito de tu trabajo."),
                PreguntaFrecuente("¿Qué es el alcance o nivel de la investigación?", "La profundidad con que se aborda el problema: exploratorio (tema poco estudiado), descriptivo (caracterizar), correlacional (asociar variables) o explicativo (establecer causas). Debe coincidir con los verbos de los objetivos."),
                PreguntaFrecuente("¿Qué diseños existen en el enfoque cuantitativo?", "Experimental (se manipula una variable y hay asignación aleatoria), cuasi-experimental (se manipula sin aleatorización) y no experimental (se observa sin intervenir). El no experimental puede ser transversal (una medición) o longitudinal (varias en el tiempo)."),
                PreguntaFrecuente("¿Y en el enfoque cualitativo?", "Estudio de caso, fenomenológico (experiencias vividas), teoría fundamentada (generar teoría desde los hallazgos alcanzados en el campo), etnográfico (cultura de un grupo), narrativo o biográfico, e investigación-acción (transformar una práctica)."),
                PreguntaFrecuente("¿Y en el enfoque mixto?", "Convergente (datos cuanti y cuali al mismo tiempo y se comparan), secuencial explicativo (primero cuanti, luego cuali para explicar) y secuencial exploratorio (primero cuali, luego cuanti para generalizar)."),
                PreguntaFrecuente("¿Qué diferencia hay entre población, muestra y unidad de análisis?", "La población es el conjunto total de casos que cumplen los criterios del estudio (cantidad); la muestra es el subconjunto del que se obtienen datos (subgrupo que oficina de fuente de recolección de datos); la unidad de análisis es quién o qué se estudia (concepto referido al sujeto de estudio: estudiantes, docentes, documentos, instituciones)."),
                PreguntaFrecuente("¿Qué tipos de muestreo hay?", "Probabilístico (aleatorio simple, sistemático, estratificado, por conglomerados), que permite generalizar, y no probabilístico (por conveniencia, intencionado, por cuotas, bola de nieve), que no permite inferir a la población. La tipología está relacionada con el enfoque. Debe haber coherencia con ello. Ejemplo: un estudio cuantitativo puede tener muestra probabilística o no probabilística; sin embargo, el estudio cualitativo no puede llevar muestra probabilística."),
                PreguntaFrecuente("¿Cómo calculo el tamaño de muestra en un estudio cuantitativo?", "Con la fórmula para poblaciones finitas o una calculadora en línea, usando nivel de confianza (habitualmente 95 %), margen de error (5 %) y tamaño de la población. Informa los valores usados. Considerar para el cálculo si se trabaja con población finita (total de sujetos es conocido o de tamaño accesible) o si población infinita (dato desconocido o en cantidad poco probable de alcanzar)."),
                PreguntaFrecuente("¿Cuántos participantes necesito en un estudio cualitativo?", "No se calcula: se busca la saturación teórica, es decir, el punto en que nuevas entrevistas ya no aportan información nueva. El número exacto será pertinente en función del tipo de entrevista. En pregrado suelen usarse entre 3 y 15 entrevistas, dependiendo del diseño y el tipo de entrevista (si es individual o grupal)"),
                PreguntaFrecuente("¿Qué son los criterios de inclusión y exclusión?", "Características que debe cumplir un caso para participar (inclusión) y condiciones que lo dejan fuera, aunque cumpla las anteriores (exclusión). Decláralos de forma explícita. Van directamente relacionados con el tipo de muestreo no probabilístico.")
            ),
            bibliografia = listOf(
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "Diseño de un estudio de caso"),
                Referencia("Flick, U. (2015). El diseño de la investigación cualitativa. Ediciones Morata.", "Decisiones de diseño en investigación cualitativa"),
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Enfoques, alcances y diseños")
            )
        ),
        Apartado(
            id = "ap_coherencia",
            titulo = "Coherencia, citas y referencias APA",
            indicaciones = listOf(
                "Revisa que título, pregunta, objetivos e hipótesis digan lo mismo (matriz de consistencia).",
                "Cita toda idea que no sea tuya con norma APA 7: autor y año en el texto.",
                "Incluye en las referencias todo lo citado, y nada que no hayas citado."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo verifico la coherencia del capítulo?", "Con una matriz de consistencia: una tabla con problema, pregunta general y específicas, objetivo general y específicos, hipótesis o supuestos y variables o categorías. Cada fila debe conectar con la siguiente."),
                PreguntaFrecuente("¿Puedo cambiar el planteamiento después?", "Sí, y es frecuente ajustarlo tras revisar la literatura o recoger datos. Si lo cambia, debe preocuparse de revisar que objetivos, metodología y conclusiones se modifiquen si es necesario para seguir alineados."),
                PreguntaFrecuente("¿Qué suele preguntar la comisión sobre este capítulo?", "Por qué elegiste el problema, cuál es el aporte nuevo, por qué esa población y no otra, y si los objetivos se cumplieron realmente."),
                PreguntaFrecuente("¿Cómo integro las citas sin copiar?", "Parafrasea con tus palabras y cita la fuente. Reserva las citas textuales para definiciones o ideas cuya redacción exacta importa, y no encadenes varias seguidas. Es importante diferenciar el parafraseo de la cita textual, dado que implican una forma distinta de evidenciarlo en el documento según el formato de la norma que regule los estándares de escritura y presentación de trabajos académicos y científicos."),
                PreguntaFrecuente("¿Qué norma de citación uso?", "En ESUCAR se utiliza la norma APA 7.ª edición. Mantén la misma norma en todo el documento y en la lista de referencias."),
                PreguntaFrecuente("¿Qué es el plagio y cómo lo evito?", "Es presentar ideas o textos ajenos como propios, incluida la paráfrasis sin cita. Se evita citando toda idea ajena y revisando el texto con el software antiplagio que use tu casa de estudios. ESUCAR utiliza TURNITIN."),
                PreguntaFrecuente("¿Puedo usar inteligencia artificial para redactar?", "En general puede apoyar la búsqueda o la revisión de estilo, pero las fuentes deben verificarse una por una y el análisis debe ser tuyo; declara su uso si la normativa lo exige. Es importante revisar la normativa interna al respecto."),
                PreguntaFrecuente("¿Cuánto debe medir el capítulo?", "Suele ser el más extenso de la tesis, por lo general entre 15 y 30 páginas en pregrado. Recorta todo lo que no se relacione con tus variables u objetivos."),
                PreguntaFrecuente("¿Cómo cierro el marco teórico?", "Con una síntesis que conecte las teorías con tu problema y, si aplica, un esquema o mapa conceptual de las variables y sus relaciones."),
                PreguntaFrecuente("¿Qué suele preguntar la comisión sobre este capítulo?", "Cuál es tu postura teórica, por qué elegiste esos autores, cómo definiste cada concepto y cómo esas definiciones se reflejan en tus instrumentos.")
            ),
            bibliografia = listOf(
                Referencia("American Psychological Association. (2022). Manual de publicaciones de la American Psychological Association (4.ª ed. en español). Editorial El Manual Moderno.", "Formato de citas en el texto y lista de referencias"),
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Coherencia entre los elementos del planteamiento")
            )
        )
    )

    private val tituloUno = listOf(
        Apartado(
            id = "t1_cap1",
            titulo = "Capítulo I revisado",
            indicaciones = listOf(
                "Incorpora las observaciones que recibiste en el anteproyecto.",
                "Confirma que pregunta, objetivos y justificación siguen alineados.",
                "Actualiza antecedentes y cifras si encontraste fuentes nuevas."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo verifico la coherencia del capítulo?", "Con una matriz de consistencia: una tabla con problema, pregunta general y específicas, objetivo general y específicos, hipótesis o supuestos y variables o categorías. Cada fila debe conectar con la siguiente."),
                PreguntaFrecuente("¿Puedo cambiar el planteamiento después?", "Sí, y es frecuente ajustarlo tras revisar la literatura o recoger datos. Si lo cambia, debe preocuparse de revisar que objetivos, metodología y conclusiones se modifiquen si es necesario para seguir alineados."),
                PreguntaFrecuente("¿Qué suele preguntar la comisión sobre este capítulo?", "Por qué elegiste el problema, cuál es el aporte nuevo, por qué esa población y no otra, y si los objetivos se cumplieron realmente."),
                PreguntaFrecuente("¿Qué es el planteamiento del problema?", "Es la exposición argumentada de una situación que requiere ser conocida o explicada. Va de lo general a lo específico: contexto, evidencia del problema, vacío de conocimiento y pregunta de investigación."),
                PreguntaFrecuente("¿Qué apartados lleva normalmente?", "Antecedentes o contextualización, descripción del problema, pregunta(s) de investigación, objetivos (general y específicos), justificación, delimitación y, según el enfoque, hipótesis o supuestos. Revisa el orden exacto en la pauta de tu carrera."),
                PreguntaFrecuente("¿Cuál es la diferencia entre un tema y un problema?", "Un tema es un área amplia (accidentes de tránsito). Un problema es una situación concreta, en un lugar, tiempo y población, que se desconoce o no se explica bien (no se sabe cómo se relaciona el consumo de alcohol con la ocurrencia de los accidentes de tránsito en la ciudad de Antofagasta)."),
                PreguntaFrecuente("¿Cómo sé si mi problema es investigable?", "Debe poder estudiarse con datos que realmente puedes obtener, en el tiempo disponible, con recursos a tu alcance y sin conflictos éticos. Si no puedes imaginar qué dato respondería la pregunta, aún no es investigable.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Planteamiento del problema"),
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "El caso como unidad de estudio")
            )
        ),
        Apartado(
            id = "t1_antecedentes",
            titulo = "Antecedentes investigativos",
            indicaciones = listOf(
                "Presenta estudios previos sobre tu problema, ojalá nacionales e internacionales.",
                "De cada uno indica autor, año, objetivo, método y hallazgo principal.",
                "Compáralos entre sí; no los pongas como una lista de resúmenes."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué estudios incluyo como antecedentes?", "Investigaciones empíricas con objetivos, variables o poblaciones similares a las tuyas, idealmente internacionales, nacionales y locales. Siempre organizadas desde lo general (global internacional) hasta lo particular (local o institucional)"),
                PreguntaFrecuente("¿Qué información presento de cada antecedente?", "Para efectos de los estudios referenciales o estados del arte, señalar autor y año, objetivo, metodología (enfoque, muestra, instrumento), principales resultados y en qué se relaciona o diferencia de tu estudio."),
                PreguntaFrecuente("¿Cómo evito que sea una lista de resúmenes?", "Agrupa los estudios por coincidencias o diferencias, compáralos y cierra cada bloque con una síntesis propia: qué se sabe, qué se contradice y qué falta.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Revisión de la literatura"),
                Referencia("Batthyány, K., & Cabrera, M. (Coords.). (2011). Metodología de la investigación en ciencias sociales: Apuntes para un curso inicial. Universidad de la República.", "Uso de antecedentes en ciencias sociales", "https://www.colibri.udelar.edu.uy/jspui/bitstream/20.500.12008/26551/1/Metodologia%20de%20la%20investigaci%c3%b3n%20en%20CCSS_Batthyany_Cabrera.pdf")
            )
        ),
        Apartado(
            id = "t1_bases",
            titulo = "Bases teóricas y conceptos",
            indicaciones = listOf(
                "Explica la teoría que sustenta tu estudio y por qué la elegiste.",
                "Define cada concepto clave con apoyo de autores.",
                "Si corresponde, incluye el marco legal o institucional de Carabineros."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo elijo la teoría que sustenta mi trabajo?", "Prefiere la que mejor explique la relación o fenómeno que estudias y que se use en investigaciones similares. Justifica por qué la eliges frente a otras. Refiérala con su título, postulado, autor, área del conocimiento desde la cual emana (psicología, sociología, educación, antropología, criminología, etc.); año de su publicación, postulado breve y justificación de su elección en relación a la vinculación que tiene con su problema de investigación."),
                PreguntaFrecuente("¿Debo presentar teorías en contraposición?", "Es recomendable mostrar distintas perspectivas y luego declarar cuál adoptas. Eso muestra dominio del tema."),
                PreguntaFrecuente("¿Cómo defino los conceptos clave?", "Presenta dos o tres definiciones de autores reconocidos, compáralas y termina con la definición que usarás en tu estudio. Esa definición es la base de la operacionalización."),
                PreguntaFrecuente("¿Qué relación tiene el marco teórico con la operacionalización de variables?", "Existe una relación directa entre estos elementos, ya que las dimensiones e indicadores de cada variable deben salir de las teorías y definiciones del marco. Si una dimensión no tiene sustento teórico, falta revisar literatura."),
                PreguntaFrecuente("¿Incluyo marco legal o contextual?", "Esto depende de lo que solicita el formato o pauta del estudio y de si el tema tiene relación o sustento en alguna normativa que regula el fenómeno (leyes, políticas públicas) o características de la institución o territorio que ayudan a interpretar los resultados.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Construcción de la perspectiva teórica"),
                Referencia("Flick, U. (2015). El diseño de la investigación cualitativa. Ediciones Morata.", "Teoría y conceptos en investigación cualitativa")
            )
        ),
        Apartado(
            id = "t1_citas",
            titulo = "Redacción y citas (APA 7)",
            indicaciones = listOf(
                "Integra las citas en tu propio texto; parafrasea en vez de copiar.",
                "Usa la norma APA 7 en todo el documento.",
                "El trabajo pasa por Turnitin: evita el plagio y revisa el uso de inteligencia artificial según la normativa."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo integro las citas sin copiar?", "Parafrasea con tus palabras y cita la fuente. Reserva las citas textuales para definiciones o ideas cuya redacción exacta importa, y no encadenes varias seguidas. Es importante diferenciar el parafraseo de la cita textual, dado que implican una forma distinta de evidenciarlo en el documento según el formato de la norma que regule los estándares de escritura y presentación de trabajos académicos y científicos."),
                PreguntaFrecuente("¿Qué norma de citación uso?", "En ESUCAR se utiliza la norma APA 7.ª edición. Mantén la misma norma en todo el documento y en la lista de referencias."),
                PreguntaFrecuente("¿Qué es el plagio y cómo lo evito?", "Es presentar ideas o textos ajenos como propios, incluida la paráfrasis sin cita. Se evita citando toda idea ajena y revisando el texto con el software antiplagio que use tu casa de estudios. ESUCAR utiliza TURNITIN."),
                PreguntaFrecuente("¿Puedo usar inteligencia artificial para redactar?", "En general puede apoyar la búsqueda o la revisión de estilo, pero las fuentes deben verificarse una por una y el análisis debe ser tuyo; declara su uso si la normativa lo exige. Es importante revisar la normativa interna al respecto."),
                PreguntaFrecuente("¿Cuánto debe medir el capítulo?", "Suele ser el más extenso de la tesis, por lo general entre 15 y 30 páginas en pregrado. Recorta todo lo que no se relacione con tus variables u objetivos."),
                PreguntaFrecuente("¿Cómo cierro el marco teórico?", "Con una síntesis que conecte las teorías con tu problema y, si aplica, un esquema o mapa conceptual de las variables y sus relaciones."),
                PreguntaFrecuente("¿Qué suele preguntar la comisión sobre este capítulo?", "Cuál es tu postura teórica, por qué elegiste esos autores, cómo definiste cada concepto y cómo esas definiciones se reflejan en tus instrumentos.")
            ),
            bibliografia = listOf(
                Referencia("American Psychological Association. (2022). Manual de publicaciones de la American Psychological Association (4.ª ed. en español). Editorial El Manual Moderno.", "Citas, paráfrasis y referencias")
            )
        ),
        Apartado(
            id = "t1_enfoque",
            titulo = "Enfoque, alcance y diseño",
            indicaciones = listOf(
                "Declara enfoque, paradigma, alcance y diseño, y justifica cada decisión.",
                "Si es un estudio de caso, define el caso y sus límites."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué enfoque elijo: cuantitativo, cualitativo o mixto?", "Cuantitativo si quieres medir, comparar o relacionar variables con datos numéricos. Cualitativo si buscas comprender significados, experiencias o procesos desde la perspectiva de los participantes. Mixto si necesitas ambas miradas y puedes integrarlas."),
                PreguntaFrecuente("¿Qué es el paradigma y debo declararlo?", "Es la postura sobre cómo se conoce la realidad: positivista o pospositivista (cuantitativo), interpretativo o constructivista (cualitativo), sociocrítico (investigación-acción) o pragmático (mixto). Muchas pautas lo piden; decláralo en un párrafo justificando su selección en relación al tema y el propósito de tu trabajo."),
                PreguntaFrecuente("¿Qué es el alcance o nivel de la investigación?", "La profundidad con que se aborda el problema: exploratorio (tema poco estudiado), descriptivo (caracterizar), correlacional (asociar variables) o explicativo (establecer causas). Debe coincidir con los verbos de los objetivos."),
                PreguntaFrecuente("¿Qué diseños existen en el enfoque cuantitativo?", "Experimental (se manipula una variable y hay asignación aleatoria), cuasi-experimental (se manipula sin aleatorización) y no experimental (se observa sin intervenir). El no experimental puede ser transversal (una medición) o longitudinal (varias en el tiempo)."),
                PreguntaFrecuente("¿Y en el enfoque cualitativo?", "Estudio de caso, fenomenológico (experiencias vividas), teoría fundamentada (generar teoría desde los hallazgos alcanzados en el campo), etnográfico (cultura de un grupo), narrativo o biográfico, e investigación-acción (transformar una práctica)."),
                PreguntaFrecuente("¿Y en el enfoque mixto?", "Convergente (datos cuanti y cuali al mismo tiempo y se comparan), secuencial explicativo (primero cuanti, luego cuali para explicar) y secuencial exploratorio (primero cuali, luego cuanti para generalizar).")
            ),
            bibliografia = listOf(
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "Tipos de estudio de caso"),
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Enfoques y diseños de investigación")
            )
        ),
        Apartado(
            id = "t1_muestra",
            titulo = "Población, muestra y participantes",
            indicaciones = listOf(
                "Distingue población, muestra y unidad de análisis.",
                "Explica el tipo de muestreo y los criterios de inclusión y exclusión."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué diferencia hay entre población, muestra y unidad de análisis?", "La población es el conjunto total de casos que cumplen los criterios del estudio (cantidad); la muestra es el subconjunto del que se obtienen datos (subgrupo que oficina de fuente de recolección de datos); la unidad de análisis es quién o qué se estudia (concepto referido al sujeto de estudio: estudiantes, docentes, documentos, instituciones)."),
                PreguntaFrecuente("¿Qué tipos de muestreo hay?", "Probabilístico (aleatorio simple, sistemático, estratificado, por conglomerados), que permite generalizar, y no probabilístico (por conveniencia, intencionado, por cuotas, bola de nieve), que no permite inferir a la población. La tipología está relacionada con el enfoque. Debe haber coherencia con ello. Ejemplo: un estudio cuantitativo puede tener muestra probabilística o no probabilística; sin embargo, el estudio cualitativo no puede llevar muestra probabilística."),
                PreguntaFrecuente("¿Cómo calculo el tamaño de muestra en un estudio cuantitativo?", "Con la fórmula para poblaciones finitas o una calculadora en línea, usando nivel de confianza (habitualmente 95 %), margen de error (5 %) y tamaño de la población. Informa los valores usados. Considerar para el cálculo si se trabaja con población finita (total de sujetos es conocido o de tamaño accesible) o si población infinita (dato desconocido o en cantidad poco probable de alcanzar)."),
                PreguntaFrecuente("¿Cuántos participantes necesito en un estudio cualitativo?", "No se calcula: se busca la saturación teórica, es decir, el punto en que nuevas entrevistas ya no aportan información nueva. El número exacto será pertinente en función del tipo de entrevista. En pregrado suelen usarse entre 3 y 15 entrevistas, dependiendo del diseño y el tipo de entrevista (si es individual o grupal)"),
                PreguntaFrecuente("¿Qué son los criterios de inclusión y exclusión?", "Características que debe cumplir un caso para participar (inclusión) y condiciones que lo dejan fuera, aunque cumpla las anteriores (exclusión). Decláralos de forma explícita. Van directamente relacionados con el tipo de muestreo no probabilístico.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Selección de la muestra"),
                Referencia("Flick, U. (2015). El diseño de la investigación cualitativa. Ediciones Morata.", "Muestreo en investigación cualitativa")
            )
        ),
        Apartado(
            id = "t1_variables",
            titulo = "Variables y categorías",
            indicaciones = listOf(
                "En estudios cuantitativos, operacionaliza cada variable (dimensiones e indicadores).",
                "En estudios cualitativos, define las categorías de análisis."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué es la operacionalización de variables?", "Traducir cada variable en algo medible. Se presenta en una tabla con variable, definición conceptual (del marco teórico), definición operacional, dimensiones, indicadores, ítems y escala de medición."),
                PreguntaFrecuente("¿Qué escalas de medición existen y por qué importan?", "Nominal, ordinal, intervalar y de razón. Determinan qué estadísticos puedes usar: no se calcula un promedio de una variable nominal, por ejemplo."),
                PreguntaFrecuente("¿Qué son las categorías en un estudio cualitativo?", "Ejes temáticos que organizan el análisis. Pueden ser apriorísticas (definidas desde el marco teórico, con subcategorías) o emergentes (surgen de los datos). Se presentan en una matriz de categorías.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Operacionalización de variables"),
                Referencia("Flick, U. (2015). El diseño de la investigación cualitativa. Ediciones Morata.", "Categorías y codificación")
            )
        ),
        Apartado(
            id = "t1_instrumentos",
            titulo = "Técnicas e instrumentos",
            indicaciones = listOf(
                "Indica qué técnica usarás (encuesta, entrevista, análisis documental) y con qué instrumento.",
                "Explica cómo validarás el instrumento (por ejemplo, juicio de expertos)."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué diferencia hay entre técnica e instrumento?", "La técnica es el procedimiento (encuesta, entrevista, observación, análisis documental, grupo focal); el instrumento es la herramienta concreta (cuestionario, guion de entrevista, pauta de observación, ficha de registro)."),
                PreguntaFrecuente("¿Puedo usar un instrumento ya existente?", "Sí, y es recomendable si está validado en una población similar. Cita a sus autores, informa su confiabilidad original y, si lo adaptas, explica qué cambiaste y por qué."),
                PreguntaFrecuente("¿Cómo construyo un instrumento propio?", "A partir de la operacionalización de objetivos que se realiza con una matriz de correspondencia, donde cada indicador genera uno o más ítems o preguntas. Luego se valida y se prueba con un piloto."),
                PreguntaFrecuente("¿Cómo valido un instrumento?", "Por juicio de expertos (validez de contenido, habitualmente con 3 a 5 jueces que evalúan claridad, pertinencia y coherencia), prueba piloto con personas similares a la muestra y, en cuantitativo, análisis de confiabilidad."),
                PreguntaFrecuente("¿Qué es la confiabilidad y cómo la calculo?", "Es la consistencia de las mediciones. En escalas tipo Likert se usa el alfa de Cronbach; valores desde 0,70 suelen considerarse aceptables. Para otro tipo de instrumentos hay procedimientos como Kappa de Cohen, Kappa de Fleiss, Alfa de Krippendorff, Coeficiente de Correlación Intraclase (CCI), etc."),
                PreguntaFrecuente("¿Cómo aseguro la calidad en un estudio cualitativo?", "Con criterios de rigor: credibilidad (triangulación, devolución a participantes), transferibilidad (descripción densa del contexto), dependencia (registro del proceso) y confirmabilidad (reflexividad del investigador).")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Recolección de datos: técnicas e instrumentos"),
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "Fuentes de información en el estudio de caso")
            )
        ),
        Apartado(
            id = "t1_procedimiento",
            titulo = "Procedimiento, ética y limitaciones",
            indicaciones = listOf(
                "Describe paso a paso cómo recolectarás y analizarás los datos.",
                "Detalla los resguardos éticos: consentimiento informado y confidencialidad.",
                "Declara las limitaciones metodológicas del estudio."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué debo describir en el procedimiento?", "Los pasos en orden: solicitud de permisos, contacto con participantes, firma de consentimientos, aplicación del instrumento (modalidad, lugar, duración), registro y resguardo de los datos."),
                PreguntaFrecuente("¿Cómo describo el plan de análisis cuantitativo?", "Indica el software (SPSS, Jamovi, R, Excel), la estadística descriptiva (frecuencias, medias, desviaciones) y la inferencial según la hipótesis, previa prueba de normalidad (por ejemplo, Pearson o Spearman para correlaciones; t de Student o U de Mann-Whitney para comparar dos grupos; chi cuadrado para variables categóricas)."),
                PreguntaFrecuente("¿Cómo describo el plan de análisis cualitativo?", "Indica la técnica (análisis de contenido, análisis temático, codificación abierta, axial y selectiva), los pasos de transcripción y codificación, y el software si lo usas (Atlas.ti, NVivo, MAXQDA o Taguette)."),
                PreguntaFrecuente("¿Qué es la triangulación?", "Contrastar la información desde distintas fuentes, técnicas, investigadores o teorías para fortalecer la credibilidad de los hallazgos."),
                PreguntaFrecuente("¿Qué resguardos éticos debo considerar?", "Consentimiento informado (y asentimiento si hay menores de edad, con autorización de sus adultos responsables), participación voluntaria, derecho a retirarse, confidencialidad y anonimato, uso exclusivo de los datos para el estudio y almacenamiento seguro."),
                PreguntaFrecuente("¿Dónde menciono las limitaciones metodológicas?", "Al final de este capítulo o en las conclusiones: tamaño o tipo de muestra, instrumento autoaplicado, sesgo de deseabilidad, diseño transversal que impide hablar de causalidad."),
                PreguntaFrecuente("¿Qué suele preguntar la comisión sobre este capítulo?", "Por qué ese enfoque y diseño, cómo elegiste la muestra, cómo validaste el instrumento, por qué esa prueba estadística o técnica de análisis, y cómo resguardaste la ética.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Análisis de datos y consideraciones éticas"),
                Referencia("Flick, U. (2015). El diseño de la investigación cualitativa. Ediciones Morata.", "Calidad y ética en investigación cualitativa")
            )
        )
    )

    private val tituloDos = listOf(
        Apartado(
            id = "t2_organizacion",
            titulo = "Organización de los resultados",
            indicaciones = listOf(
                "Ordena los resultados por objetivo específico.",
                "Revisa y depura los datos antes de analizarlos."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo ordeno el capítulo?", "Por objetivos específicos (o por hipótesis o categorías). Primero una caracterización de la muestra o de los participantes, luego un apartado por objetivo y al final la discusión."),
                PreguntaFrecuente("¿Resultados, análisis y discusión son lo mismo?", "No. Los resultados son los datos obtenidos; el análisis los describe e interpreta; la discusión los compara con el marco teórico y los antecedentes. Algunas pautas los separan en apartados y otras los integran."),
                PreguntaFrecuente("¿Qué debo hacer antes de analizar?", "Preparar los datos: revisar respuestas incompletas o inválidas, codificar, construir la base de datos (cuantitativo) o transcribir textualmente las entrevistas (cualitativo). Informa cuántos casos quedaron válidos.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Presentación de resultados")
            )
        ),
        Apartado(
            id = "t2_cuanti",
            titulo = "Análisis cuantitativo",
            indicaciones = listOf(
                "Presenta estadística descriptiva y, si corresponde, inferencial.",
                "Numera y titula tablas y gráficos, y coméntalos en el texto."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué incluye el análisis descriptivo?", "Frecuencias y porcentajes para variables categóricas; media, mediana, desviación estándar, mínimo y máximo para variables numéricas."),
                PreguntaFrecuente("¿Cuándo uso estadística inferencial?", "Cuando quieres probar hipótesis o generalizar desde una muestra probabilística. Si la muestra es por conveniencia, puedes usarla, pero advierte que los resultados no se generalizan a la población."),
                PreguntaFrecuente("¿Cómo elijo la prueba estadística correcta?", "Según el objetivo (relacionar o comparar), la escala de las variables, el número de grupos y si los datos siguen una distribución normal. Con normalidad se usan pruebas paramétricas; sin ella, no paramétricas."),
                PreguntaFrecuente("¿Cómo interpreto el valor p?", "Si p es menor que el nivel de significancia (habitualmente 0,05), se rechaza la hipótesis nula. Un resultado significativo no indica que la relación sea fuerte ni causal."),
                PreguntaFrecuente("¿Qué es el tamaño del efecto y debo informarlo?", "Indica la magnitud de la relación o diferencia (por ejemplo, el coeficiente r o la d de Cohen). Es recomendable informarlo junto al valor p porque muestra la relevancia práctica."),
                PreguntaFrecuente("¿Cómo presento tablas y gráficos?", "Numerados, con título, fuente y nota cuando haga falta, según la norma APA. Cada tabla o gráfico se comenta en el texto destacando lo principal, sin repetir todos los números. Todas las tablas y gráficos (figuras) se enlistan en un índice propio para tablas y propio para figuras. Independiente del índice de contenidos o materias."),
                PreguntaFrecuente("¿Tabla o gráfico?", "Tabla cuando el lector necesita valores exactos; gráfico cuando importa ver una tendencia, una comparación o una distribución. No muestres los mismos datos en ambos formatos.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Análisis cuantitativo de datos"),
                Referencia("American Psychological Association. (2022). Manual de publicaciones de la American Psychological Association (4.ª ed. en español). Editorial El Manual Moderno.", "Formato de tablas y figuras")
            )
        ),
        Apartado(
            id = "t2_cuali",
            titulo = "Análisis cualitativo",
            indicaciones = listOf(
                "Pasa de las transcripciones a categorías y hallazgos.",
                "Usa citas textuales de participantes protegiendo su identidad."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo paso de las transcripciones al análisis?", "Lee varias veces, asigna códigos a fragmentos con sentido, agrupa los códigos en subcategorías y categorías, y busca relaciones entre ellas. Registra tus decisiones en un libro de códigos. Se pueden utilizar número o colores para codificar y posteriormente agrupar las similitudes."),
                PreguntaFrecuente("¿Cómo presento los hallazgos cualitativos?", "Por categoría: una descripción interpretativa, citas textuales breves de los participantes que la ilustren y una síntesis. Se pueden acompañar de matrices de significado que ilustren de mejor forma las relaciones entre las categorías (redes o mapas de categorías)."),
                PreguntaFrecuente("¿Cuántas citas textuales de participantes incluyo?", "Las necesarias para sostener cada interpretación, normalmente dos o tres por subcategoría. Las citas ilustran el análisis; no lo reemplazan."),
                PreguntaFrecuente("¿Cómo protejo la identidad en las citas textuales?", "Con códigos (E1_que significa entrevistado_ 1, E2, Docente A, Docente B, Estudiante 1, Estudiante 2; Sujeto 1, Sujeto 2. etc) y eliminando nombres, lugares u otros datos que permitan identificar a la persona."),
                PreguntaFrecuente("¿Qué hago con hallazgos que no esperaba?", "Si son hallazgos relacionados con el tema y/o los objetivos, se incluyen como “categorías emergentes”, ya que surgen del propio trabajo de campo. Suelen ser de los aportes más valiosos del estudio.")
            ),
            bibliografia = listOf(
                Referencia("Flick, U. (2015). El diseño de la investigación cualitativa. Ediciones Morata.", "Análisis de datos cualitativos"),
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "Interpretación en el estudio de caso")
            )
        ),
        Apartado(
            id = "t2_discusion",
            titulo = "Discusión e interpretación",
            indicaciones = listOf(
                "Compara tus hallazgos con los antecedentes del marco teórico.",
                "Explica coincidencias y diferencias sin sobreinterpretar."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Cómo escribo la discusión?", "Para cada dimensión principal: qué se encontró, con qué estudios o teorías coincide, con cuáles difiere y por qué podría ser. Cierra con lo que el hallazgo aporta a la investigación."),
                PreguntaFrecuente("¿Qué hago si mis resultados contradicen la teoría o mi hipótesis?", "Repórtalos tal cual. Un resultado no esperado no es un error: explícalo con posibles razones (contexto, muestra, instrumento) y relaciónalo con estudios que lo respalden."),
                PreguntaFrecuente("¿Cómo evito sobreinterpretar?", "No afirmes causalidad con un diseño correlacional, no generalices con muestras no probabilísticas y distingue entre lo que dicen los datos y tu interpretación. Resguarda siempre la pertinencia y coherencia del estudio."),
                PreguntaFrecuente("¿En qué tiempo verbal redacto?", "Hay diversas formas: una alternativa es colocar los resultados en pasado (se encontró; los participantes señalaron) y las interpretaciones, junto a lo que dice la teoría, en presente. Otra opción sería todo en tiempo neutral (se expone, se identifica, se establece; se concluye, se ha identificado, se ha concluido, se ha establecido, etc.)"),
                PreguntaFrecuente("¿Qué va en anexos y qué en el cuerpo?", "En el cuerpo, las tablas y figuras clave para cada objetivo. Solo aquellos más relevantes o significativos en función de las dimensiones o indicadores asociados a ellos. En anexos: instrumentos, consentimientos, planillas completas de software, transcripciones o matrices extensas."),
                PreguntaFrecuente("¿Qué suele preguntar la comisión sobre este capítulo?", "Qué significa un resultado específico, por qué usaste esa prueba, qué explica un hallazgo inesperado y cómo se relacionan tus resultados con los estudios previos que citaste.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Discusión de resultados"),
                Referencia("Quintero, V. L., Palet, D., Ávila, J. E., Olivares, D., & Olivares, S. L. (2017). Desarrollo del pensamiento crítico mediante la aplicación del aprendizaje basado en problemas. Psicología Escolar e Educacional, 21(1), 65–77.", "Pensamiento crítico al interpretar evidencia", "https://www.redalyc.org/pdf/2823/282351997008.pdf")
            )
        ),
        Apartado(
            id = "t2_conclusiones",
            titulo = "Conclusiones",
            indicaciones = listOf(
                "Responde la pregunta de investigación.",
                "Redacta una conclusión por cada objetivo específico.",
                "No presentes datos nuevos en este capítulo."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué son las conclusiones?", "La síntesis interpretativa de los hallazgos más importantes y su respuesta a la pregunta de investigación. No son un resumen de toda la tesis ni una repetición de resultados."),
                PreguntaFrecuente("¿Qué apartados suele tener el capítulo?", "Conclusiones por objetivo específico, conclusión general (respuesta a la pregunta y al objetivo general), verificación de hipótesis si las hubo, aportes, limitaciones, recomendaciones y proyecciones o líneas futuras."),
                PreguntaFrecuente("¿Cómo redacto una conclusión por objetivo?", "Retoma el objetivo, indica en qué medida se cumplió y expresa el hallazgo principal en pocas frases, con su sentido o implicancia. Ejemplo: En relación con el objetivo 2, se concluye que…"),
                PreguntaFrecuente("¿Qué pasa si un objetivo no se cumplió por completo?", "Decláralo con honestidad y explica por qué (acceso, tiempo, tasa de respuesta). Es preferible a forzar una conclusión que los datos no sostienen."),
                PreguntaFrecuente("¿Cómo respondo la pregunta de investigación?", "De manera explícita y directa, integrando las conclusiones específicas en una respuesta global. Si alguien leyera solo ese párrafo, debería saber qué encontró tu estudio."),
                PreguntaFrecuente("¿Cómo informo la verificación de hipótesis?", "Indica si cada hipótesis se acepta o se rechaza, con el respaldo estadístico que lo sostiene (prueba, valor p) y una breve interpretación.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Elaboración de conclusiones")
            )
        ),
        Apartado(
            id = "t2_aportes",
            titulo = "Aportes, limitaciones y recomendaciones",
            indicaciones = listOf(
                "Señala los aportes del estudio para Carabineros y para el conocimiento.",
                "Declara las limitaciones y propone recomendaciones concretas."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué son los aportes del estudio?", "Lo que la tesis agrega: conocimiento sobre un contexto no estudiado, confirmación o matiz de una teoría, un instrumento nuevo, información útil para una institución o política. Deben conectar con los elementos argumentados en la justificación contenida en el capítulo I."),
                PreguntaFrecuente("¿Por qué debo declarar limitaciones?", "Porque muestran rigor y ayudan a leer correctamente los resultados. Incluye limitaciones de muestra, instrumento, diseño o contexto, y cómo afectan el alcance de las conclusiones."),
                PreguntaFrecuente("¿Cómo formulo recomendaciones?", "Deben derivarse de los hallazgos y dirigirse a destinatarios concretos (institución, profesionales, autoridades, familias), con acciones viables. Evita recomendaciones genéricas que no se apoyen en tus resultados. Elabora una propuesta global que resulte factible y que identifique recursos, plazos, responsables, líneas de acción, etc."),
                PreguntaFrecuente("¿Qué son las proyecciones o líneas futuras de investigación?", "Preguntas que surgieron o quedaron abiertas: ampliar la muestra, usar otro diseño, estudiar otra población o incorporar variables nuevas."),
                PreguntaFrecuente("¿Puedo incluir una reflexión personal o profesional?", "Muchas instituciones lo permiten o lo piden (por ejemplo, aportes a la formación profesional). Hazlo en un apartado breve y separado de las conclusiones científicas. Si no lo piden, es recomendable tenerlo presente en caso de preguntas en una eventual instancia de defensa o sustentación.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Limitaciones y recomendaciones")
            )
        ),
        Apartado(
            id = "t2_cierre",
            titulo = "Errores frecuentes y cierre",
            indicaciones = listOf(
                "Verifica que las conclusiones estén alineadas con todo el trabajo.",
                "Revisa la lista de verificación antes de entregar."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿Qué errores son comunes en las conclusiones?", "Presentar datos o citas nuevos, repetir tablas, concluir sobre aspectos que no se estudiaron, generalizar más allá de la muestra o desconectarse de los objetivos."),
                PreguntaFrecuente("¿Debo citar autores en las conclusiones?", "Por lo general no, o muy poco; la comparación con autores corresponde a la discusión. Algunas pautas aceptan referencias puntuales para situar un aporte."),
                PreguntaFrecuente("¿Qué extensión deben tener?", "Suelen ocupar entre 3 y 8 páginas. Lo importante es que cada objetivo tenga su conclusión y que la pregunta quede respondida."),
                PreguntaFrecuente("¿Cómo verifico que las conclusiones están alineadas con todo el trabajo?", "Compáralas lado a lado con la matriz de consistencia: cada objetivo y pregunta del capítulo I debe tener su respuesta aquí, sostenida por un resultado del capítulo IV."),
                PreguntaFrecuente("¿Qué suele preguntar la comisión sobre este capítulo?", "Cuál es el principal aporte, qué harías distinto, cómo se aplican tus resultados en la práctica y qué investigarías a continuación.")
            ),
            bibliografia = listOf(
                Referencia("American Psychological Association. (2022). Manual de publicaciones de la American Psychological Association (4.ª ed. en español). Editorial El Manual Moderno.", "Revisión final de citas y referencias")
            )
        ),
        Apartado(
            id = "t2_defensa",
            titulo = "Resumen, matriz de consistencia y defensa",
            indicaciones = listOf(
                "Prepara un resumen que muestre problema, método, resultados y conclusiones.",
                "Usa la matriz de consistencia para preparar la defensa.",
                "La defensa dura entre 20 y 25 minutos ante la comisión."
            ),
            preguntasFrecuentes = listOf(
                PreguntaFrecuente("¿En qué orden conviene escribir la tesis?", "Planteamiento y marco teórico primero, luego metodología, recolección, análisis y conclusiones. El resumen y la introducción se escriben al final, cuando ya conoces los resultados."),
                PreguntaFrecuente("¿Qué debe contener el resumen o abstract?", "En unas 150 a 300 palabras: problema, objetivo, metodología (enfoque, muestra, instrumento), resultados principales y conclusión, más 3 a 5 palabras clave. Muchas carreras lo piden también en inglés."),
                PreguntaFrecuente("¿Qué diferencia hay entre la introducción y el planteamiento del problema?", "La introducción presenta brevemente el tema, el propósito y la estructura de la tesis capítulo a capítulo. El planteamiento desarrolla y argumenta el problema en profundidad."),
                PreguntaFrecuente("¿Qué es la matriz de consistencia y por qué es tan útil?", "Una tabla que alinea problema, preguntas, objetivos, hipótesis o supuestos, variables o categorías, dimensiones, técnicas e instrumentos. Sirve para detectar incoherencias y es un excelente apoyo para la defensa."),
                PreguntaFrecuente("¿Cómo trabajo con mi profesor guía?", "Acuerda un calendario de entregas parciales por capítulo, envía avances con anticipación y registra los comentarios con sus respuestas. Las observaciones no resueltas suelen reaparecer en la comisión."),
                PreguntaFrecuente("¿Cómo preparo la defensa?", "El instructivo de ESUCAR contempla una presentación 20 a 25 minutos. La estructura es entregada por los docentes y basada en las etapas centrales del método científico. Es decir, focaliza problema de investigación, objetivos, metodología, resultados claves y conclusiones. Se recomienda ensayar al menos 4 veces para organizar los tiempos, los contenidos y las habilidades de oratoria.")
            ),
            bibliografia = listOf(
                Referencia("Hernández-Sampieri, R., & Mendoza, C. P. (2018). Metodología de la investigación: Las rutas cuantitativa, cualitativa y mixta. McGraw-Hill Interamericana.", "Reporte de resultados de la investigación"),
                Referencia("Stake, R. E. (2020). Investigación con estudio de casos. Ediciones Morata.", "Escritura del informe del caso")
            )
        )
    )
}
