package com.eiprilcrim.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.eiprilcrim.data.entity.CasoEntity
import com.eiprilcrim.data.entity.GlosarioEntity
import com.eiprilcrim.data.entity.ProtocoloEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "eiprilcrim_database"
            )
            .fallbackToDestructiveMigration()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(INSTANCE ?: return@launch)
                    }
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        val database = INSTANCE ?: return@launch
                        if (database.casoDao().obtenerTodos().isEmpty()) {
                            seedDatabase(database)
                        }
                    }
                }
            })
            .build()

            INSTANCE = instance
            instance
        }
    }

    private suspend fun seedDatabase(db: AppDatabase) {
        val casosIniciales = listOf(
            CasoEntity(
                id = 1,
                titulo = "Observación y registro de indicios",
                descripcion = "Análisis inicial y preservación fotográfica de la evidencia en el lugar de los hechos.",
                categoria = "Criminalística de Campo",
                nivel = "Fácil"
            ),
            CasoEntity(
                id = 2,
                titulo = "Reconstrucción de una secuencia",
                descripcion = "Estudio de la dinámica de los hechos y cronología de indicios.",
                categoria = "Análisis Secuencial",
                nivel = "Medio"
            ),
            CasoEntity(
                id = 3,
                titulo = "Contraste de hipótesis",
                descripcion = "Evaluación de hipótesis criminológicas enfrentadas y validez de pruebas.",
                categoria = "Metodología Forense",
                nivel = "Difícil"
            ),
            CasoEntity(
                id = 4,
                titulo = "Balística y trayectorias balísticas",
                descripcion = "Determinación de la trayectoria de proyectiles, orificios de entrada y salida, y ángulos de disparo.",
                categoria = "Balística Forense",
                nivel = "Difícil"
            ),
            CasoEntity(
                id = 5,
                titulo = "Identificación de huellas dactilares latentes",
                descripcion = "Revelado y levantamiento de crestas papilares en superficies lisas y porosas utilizando polvos y reactivos.",
                categoria = "Lofoscopía",
                nivel = "Medio"
            )
        )
        db.casoDao().insertarTodos(casosIniciales)

        val glosarioInicial = listOf(
            GlosarioEntity(id = 1, termino = "Cadena de Custodia", definicion = "Procedimiento de control que se aplica al indicio o evidencia física para garantizar su autenticidad e integridad."),
            GlosarioEntity(id = 2, termino = "Criminogénesis", definicion = "Estudio de las causas, factores y condiciones que dan origen a la conducta antisocial."),
            GlosarioEntity(id = 3, termino = "Dactiloscopía", definicion = "Disciplina que se encarga del estudio, clasificación y comparación de las impresiones dactilares."),
            GlosarioEntity(id = 4, termino = "Indicio", definicion = "Todo objeto, marca, huella o señal producido en la comisión de un hecho presuntamente delictivo."),
            GlosarioEntity(id = 5, termino = "Victimología", definicion = "Estudio científico de las víctimas en sus aspectos biológicos, psicológicos y sociológicos.")
        )
        db.glosarioDao().insertarTodos(glosarioInicial)

        val protocolosIniciales = listOf(
            ProtocoloEntity(
                id = 1,
                nombre = "Preservación del Lugar del Hecho",
                descripcion = "Acordonamiento de la zona, acristalamiento y registro de accesos autorizados.",
                pasosDelimitados = "1. Acordonar el área primaria y secundaria.||2. Establecer una ruta segura de acceso para peritos.||3. Registrar a toda persona autorizada en la escena.||4. Evitar cualquier manipulación o contaminación de indicios."
            ),
            ProtocoloEntity(
                id = 2,
                nombre = "Fijación Fotográfica Forense",
                descripcion = "Toma de fotografías panorámicas, plano medio y gran acercamiento con escala métrica.",
                pasosDelimitados = "1. Fotografías panorámicas generales de la escena.||2. Tomas en plano medio asociando los indicios entre sí.||3. Acercamientos con testigo métrico a cada indicio.||4. Registro minucioso en la ficha pericial."
            ),
            ProtocoloEntity(
                id = 3,
                nombre = "Embalaje de Evidencia Biológica",
                descripcion = "Secado previo al aire, uso de bolsas de papel estériles y etiquetado con sello de inviolabilidad.",
                pasosDelimitados = "1. Secado al aire en ambiente controlado sin calor directo.||2. Colocación en bolsa o sobre de papel sin plastificar.||3. Sellado hermético con cinta de inviolabilidad.||4. Rotulado y firma de cadena de custodia."
            ),
            ProtocoloEntity(
                id = 4,
                nombre = "Recolección de Indicios Balísticos",
                descripcion = "Técnicas seguras para el levantamiento de casquillos, ojivas y armas de fuego.",
                pasosDelimitados = "1. Ubicación y marcaje con testigo métrico.||2. Uso de guantes y pinzas con protecciones de goma.||3. Embalaje individual en cajas rígidas etiquetadas.||4. Cadena de custodia y registro balístico."
            ),
            ProtocoloEntity(
                id = 5,
                nombre = "Levantamiento de Huellas Dactilares",
                descripcion = "Aplicación de polvos magnéticos y reactivos químicos para revelar impresiones latentes.",
                pasosDelimitados = "1. Inspección lumínica tangencial de la superficie.||2. Revelado con polvo negro o magnético según el fondo.||3. Fijación fotográfica en plano de detalle.||4. Levantamiento con cinta gel o transparente y traslado a cartilla."
            )
        )
        db.protocoloDao().insertarTodos(protocolosIniciales)
    }
}
