package cl.duoc.tutorvirtual.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

/*
 * Tablas de la base de datos local (Room / SQLite).
 *
 * Los id son texto (UUID) y no números autoincrementales: así, si más adelante
 * los datos se sincronizan con la nube, no chocan los id creados en teléfonos distintos.
 * Los enums se guardan como texto (su nombre) para no necesitar convertidores.
 */

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val correo: String,
    val rol: String,              // Rol.name
    val grado: String?,           // solo estudiantes
    val hashContrasena: String,   // nunca se guarda la contraseña en texto plano
    val sal: String,
    val creadoEn: Long
)

/** Un cuaderno: el Trabajo de Título de una asignatura. */
@Entity(
    tableName = "trabajos",
    foreignKeys = [
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["docenteAsignaturaId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["profesorGuiaId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [
        Index(value = ["codigoInvitacion"], unique = true),
        Index("docenteAsignaturaId"),
        Index("profesorGuiaId")
    ]
)
data class TrabajoEntity(
    @PrimaryKey val id: String,
    val titulo: String,
    val tituloDefinitivo: Boolean,     // false = nombre provisorio
    val programa: String,              // Programa.name
    val asignatura: String,            // Asignatura.name
    val codigoInvitacion: String,      // ej. ESU-4F7K, para invitar compañeros
    val docenteAsignaturaId: String?,  // profesor que dicta la asignatura
    val profesorGuiaId: String?,       // solo Título I y II
    val estado: String,                // EstadoCuaderno.name
    val nota: Double?,
    val comentarioEvaluacion: String?,
    val evaluadoEn: Long?,
    val creadoPor: String,
    val creadoEn: Long,
    val actualizadoEn: Long
)

/** Tabla intermedia: qué estudiantes pertenecen a qué cuaderno (muchos a muchos). */
@Entity(
    tableName = "integrantes",
    primaryKeys = ["trabajoId", "usuarioId"],
    foreignKeys = [
        ForeignKey(entity = TrabajoEntity::class, parentColumns = ["id"], childColumns = ["trabajoId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("usuarioId")]
)
data class IntegranteEntity(
    val trabajoId: String,
    val usuarioId: String,
    val fechaIngreso: Long
)

/** Cada archivo (Word o PDF) que suben los estudiantes es una versión nueva; nunca se sobrescribe. */
@Entity(
    tableName = "versiones",
    foreignKeys = [
        ForeignKey(entity = TrabajoEntity::class, parentColumns = ["id"], childColumns = ["trabajoId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["subidoPor"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("trabajoId"), Index("subidoPor")]
)
data class VersionEntity(
    @PrimaryKey val id: String,
    val trabajoId: String,
    val numero: Int,              // 1, 2, 3... dentro del cuaderno
    val nombreArchivo: String,
    val rutaLocal: String,        // copia del archivo dentro de la app
    val tipoMime: String,
    val tamanoBytes: Long,
    val nota: String,             // qué cambió (opcional)
    val subidoPor: String,
    val subidoEn: Long
)

/** Observación del profesor sobre un apartado, con ubicación en el documento. */
@Entity(
    tableName = "observaciones",
    foreignKeys = [
        ForeignKey(entity = TrabajoEntity::class, parentColumns = ["id"], childColumns = ["trabajoId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["autorId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("trabajoId"), Index("autorId")]
)
data class ObservacionEntity(
    @PrimaryKey val id: String,
    val trabajoId: String,
    val apartadoId: String,       // id del apartado en ContenidoAcademico
    val versionNumero: Int,       // versión revisada
    val tipo: String,             // TipoObservacion.name
    val pagina: Int?,
    val parrafo: Int?,
    val referencia: String,
    val texto: String,
    val autorId: String,
    val creadaEn: Long,
    val corregida: Boolean
)

/** Historial de modificaciones: queda registro de cada acción y de quién la hizo. */
@Entity(
    tableName = "historial",
    foreignKeys = [
        ForeignKey(entity = TrabajoEntity::class, parentColumns = ["id"], childColumns = ["trabajoId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("trabajoId"), Index("usuarioId")]
)
data class HistorialEntity(
    @PrimaryKey val id: String,
    val trabajoId: String,
    val usuarioId: String,
    val accion: String,           // AccionHistorial.name
    val detalle: String,
    val fecha: Long
)

/* ---------- Resultados de consultas ---------- */

/** Un cuaderno con sus estudiantes y sus dos docentes. */
data class TrabajoConIntegrantes(
    @Embedded val trabajo: TrabajoEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = IntegranteEntity::class,
            parentColumn = "trabajoId",
            entityColumn = "usuarioId"
        )
    )
    val estudiantes: List<UsuarioEntity>,
    @Relation(parentColumn = "docenteAsignaturaId", entityColumn = "id")
    val docenteAsignatura: UsuarioEntity?,
    @Relation(parentColumn = "profesorGuiaId", entityColumn = "id")
    val profesorGuia: UsuarioEntity?
)

data class VersionConAutor(
    @Embedded val version: VersionEntity,
    val autorNombre: String
)

data class ObservacionConAutor(
    @Embedded val observacion: ObservacionEntity,
    val autorNombre: String
)

data class HistorialConAutor(
    @Embedded val entrada: HistorialEntity,
    val autorNombre: String
)
