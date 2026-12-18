<template>
  <v-container class="home-container" fluid>

    <!-- Botón cerrar sesión -->
    <v-btn
      class="btnAtras"
      icon
      style="position: absolute; top: 16px; left: 26px; z-index: 1;"
      @click="cerrarSesion"
      variant="text"
    >
      <v-icon>mdi-arrow-left</v-icon>
    </v-btn>

    <!-- Barra de búsqueda -->
    <v-row justify="center" class="mt-4">
      <v-col cols="12" md="8" lg="6">
        <v-text-field
          v-model="busqueda"
          placeholder="Buscar negocios..."
          prepend-inner-icon="mdi-magnify"
          variant="solo"
          rounded
          density="comfortable"
          hide-details
          clearable
          @focus="mostrarReportes = true"
        />
      </v-col>
    </v-row>

    <!-- Panel de reportes -->
    <v-expand-transition>
      <v-row v-if="mostrarReportes" justify="center">
        <v-col cols="12" md="8" lg="6">
          <v-card class="pa-3" elevation="2" color="grey-lighten-5">

            <p class="text-caption font-weight-bold mb-2 text-medium-emphasis">
              Filtros rápidos
            </p>

            <div class="d-flex ga-2 flex-wrap mb-2">
              <v-chip
                v-for="tipo in tiposDisponibles"
                :key="tipo.id"
                :color="filtroTipo === tipo.id ? 'primary' : 'default'"
                :variant="filtroTipo === tipo.id ? 'flat' : 'tonal'"
                size="small"
                @click="filtrarPorTipo(tipo.id)"
              >
                <v-icon start size="14">mdi-shape</v-icon>
                {{ tipo.nombre }}
              </v-chip>
            </div>

            <v-divider class="my-2" />

            <div class="d-flex ga-2 flex-wrap">
              <v-chip color="amber-darken-2" variant="tonal" size="small" @click="buscarMejorValorados">
                <v-icon start size="14">mdi-trophy</v-icon>
                Mejor valorados
              </v-chip>

              <v-chip color="success" variant="tonal" size="small" @click="buscarConResennas">
                <v-icon start size="14">mdi-comment-check</v-icon>
                Con reseñas
              </v-chip>

              <v-chip color="info" variant="tonal" size="small" @click="mostrarUbicacion = !mostrarUbicacion">
                <v-icon start size="14">mdi-map-marker</v-icon>
                Por ubicación
              </v-chip>

              <v-chip color="purple" variant="tonal" size="small" @click="mostrarPorServicio = !mostrarPorServicio">
                <v-icon start size="14">mdi-tools</v-icon>
                Por servicio
              </v-chip>

              <v-chip color="teal" variant="tonal" size="small" @click="mostrarPorResenna = !mostrarPorResenna">
                <v-icon start size="14">mdi-comment-text-multiple</v-icon>
                Reseñas por negocio
              </v-chip>

              <v-chip color="deep-orange" variant="tonal" size="small" @click="mostrarPorFecha = !mostrarPorFecha">
                <v-icon start size="14">mdi-calendar-range</v-icon>
                Promociones por fecha
              </v-chip>

              <v-chip v-if="hayFiltros" color="error" variant="flat" size="small" @click="limpiarFiltros">
                <v-icon start size="14">mdi-close</v-icon>
                Limpiar
              </v-chip>
            </div>

            <!-- Input ubicación -->
            <v-expand-transition>
              <div v-if="mostrarUbicacion" class="mt-3">
                <v-text-field
                  v-model="filtroUbicacion"
                  label="Escribe la ubicación..."
                  prepend-inner-icon="mdi-map-marker"
                  variant="outlined"
                  density="compact"
                  hide-details
                  clearable
                  @keyup.enter="filtrarPorUbicacion"
                  class="mb-2"
                />
                <v-btn size="small" color="primary" @click="filtrarPorUbicacion">
                  <v-icon class="mr-1">mdi-magnify</v-icon>
                  Buscar
                </v-btn>
              </div>
            </v-expand-transition>

            <!-- Input servicio -->
            <v-expand-transition>
              <div v-if="mostrarPorServicio" class="mt-3">
                <v-select
                  v-model="filtroServicio"
                  :items="serviciosDisponibles"
                  item-title="nombre"
                  item-value="id"
                  label="Elige un servicio"
                  prepend-inner-icon="mdi-tools"
                  variant="outlined"
                  density="compact"
                  hide-details
                  class="mb-2"
                />
                <v-btn size="small" color="purple" @click="filtrarPorServicio">
                  <v-icon class="mr-1">mdi-magnify</v-icon>
                  Buscar
                </v-btn>
              </div>
            </v-expand-transition>

            <!-- Select negocio (reseñas) -->
            <v-expand-transition>
              <div v-if="mostrarPorResenna" class="mt-3">
                <v-select
                  v-model="filtroNegocio"
                  :items="negociosDisponibles"
                  item-title="nombre"
                  item-value="idnegocio"
                  label="Elige un negocio"
                  prepend-inner-icon="mdi-store"
                  variant="outlined"
                  density="compact"
                  hide-details
                  class="mb-2"
                  @update:model-value="resetearModos"
                />
                <v-btn size="small" color="teal" @click="buscarResennasPorNegocio">
                  <v-icon class="mr-1">mdi-magnify</v-icon>
                  Buscar
                </v-btn>
              </div>
            </v-expand-transition>

            <!-- Inputs fecha (promociones) -->
            <v-expand-transition>
              <div v-if="mostrarPorFecha" class="mt-3">
                <div class="d-flex ga-2 flex-wrap mb-2">
                  <v-text-field
                    v-model="filtroFechaInicio"
                    label="Desde"
                    type="date"
                    variant="outlined"
                    density="compact"
                    :min="hoy"
                    :rules="[validarFechaCompleta, validarFechaNoPasada]"
                    hide-details="auto"
                    style="max-width: 180px;"
                  />
                  <v-text-field
                    v-model="filtroFechaFin"
                    label="Hasta"
                    type="date"
                    variant="outlined"
                    density="compact"
                    :min="filtroFechaInicio || hoy"
                    :rules="[validarFechaCompleta, validarFechaNoPasada, validarFechaFinMayorInicio]"
                    hide-details="auto"
                    style="max-width: 180px;"
                  />
                </div>
                <v-btn
                  size="small"
                  color="deep-orange"
                  :disabled="!filtroFechaInicio || !filtroFechaFin"
                  @click="buscarPromocionesPorFecha"
                >
                  <v-icon class="mr-1">mdi-magnify</v-icon>
                  Buscar
                </v-btn>
              </div>
            </v-expand-transition>

            <v-btn icon size="small" variant="text" class="mt-2" @click="mostrarReportes = false">
              <v-icon>mdi-chevron-up</v-icon>
            </v-btn>
          </v-card>
        </v-col>
      </v-row>
    </v-expand-transition>

    <!-- ============ RESULTADOS ============ -->
    <div v-if="hayResultados">
      <v-row justify="center" class="mt-6">
        <v-col cols="12" md="8" lg="6">

          <div class="d-flex align-center mb-3">
            <v-icon color="primary" class="mr-2">{{ iconoResultados }}</v-icon>
            <h2 class="text-h6 font-weight-bold">{{ tituloResultados }}</h2>
            <v-spacer />
            <v-btn variant="text" color="error" size="small" @click="limpiarFiltros">
              <v-icon size="18" class="mr-1">mdi-close</v-icon>
              Limpiar
            </v-btn>
          </div>

          <div v-if="cargando" class="text-center py-6">
            <v-progress-circular indeterminate color="primary" />
            <p class="mt-2 text-medium-emphasis">Buscando...</p>
          </div>

          <div v-else-if="resultadosBusqueda.length === 0" class="text-center py-8 text-medium-emphasis">
            <v-icon size="48" class="mb-2">mdi-emoticon-sad-outline</v-icon>
            <p>No se encontraron resultados.</p>
          </div>

          <!-- RESULTADOS: RESEÑAS -->
          <template v-else-if="modoResenna">
            <v-card v-for="res in resultadosBusqueda" :key="res.id" class="mb-3" elevation="2">
              <div class="pa-3">
                <div class="d-flex align-center mb-2">
                  <v-avatar color="teal" size="36">
                    <v-icon color="white" size="20">mdi-account</v-icon>
                  </v-avatar>
                  <div class="ml-3 flex-grow-1">
                    <p class="font-weight-bold mb-0">
                      {{ res.idusuario }}
                      <v-chip size="x-small" color="teal" variant="tonal" class="ml-2">
                        {{ res.nombreNegocio || res.idnegocio }}
                      </v-chip>
                    </p>
                    <div class="d-flex">
                      <v-icon
                        v-for="n in 5"
                        :key="n"
                        size="14"
                        :color="n <= res.cantidadestrellas ? 'amber' : 'grey-lighten-2'"
                      >
                        mdi-star
                      </v-icon>
                    </div>
                  </div>
                </div>
                <p class="text-body-2 mb-0">{{ res.opinion }}</p>
              </div>
            </v-card>
          </template>

          <!-- RESULTADOS: PROMOCIONES -->
          <template v-else-if="modoPromocion">
            <v-card v-for="promo in resultadosBusqueda" :key="promo.idpromocion" class="mb-3" elevation="2">
              <div class="d-flex align-center pa-3">
                <v-avatar color="deep-orange" size="40">
                  <v-icon color="white">mdi-sale</v-icon>
                </v-avatar>
                <div class="ml-3 flex-grow-1">
                  <p class="font-weight-bold mb-0">{{ promo.descripcion }}</p>
                  <p class="text-caption text-medium-emphasis mb-0">
                    {{ promo.nombreNegocio || promo.idnegocio }}
                  </p>
                  <p class="text-caption text-medium-emphasis mb-0">
                    Del {{ promo.fechainicio }} al {{ promo.fechafin }}
                  </p>
                </div>
              </div>
            </v-card>
          </template>

          <!-- RESULTADOS: NEGOCIOS -->
          <template v-else>
            <v-card
              v-for="(neg, index) in resultadosBusqueda"
              :key="neg.idnegocio"
              class="mb-3"
              elevation="2"
              style="cursor: pointer;"
              @click="irAlNegocio(neg.idnegocio)"
            >
              <div class="d-flex align-center pa-3">
                <v-avatar
                  v-if="modoValorados"
                  :color="index === 0 ? 'amber' : index === 1 ? 'grey' : index === 2 ? 'orange' : 'primary'"
                  size="32"
                  class="mr-3"
                >
                  <span class="text-white font-weight-bold">{{ index + 1 }}</span>
                </v-avatar>

                <v-avatar color="primary" size="48" class="mr-3">
                  <v-img v-if="neg.logo" :src="neg.logo" cover />
                  <v-icon v-else color="white">mdi-store</v-icon>
                </v-avatar>

                <div class="flex-grow-1">
                  <p class="font-weight-bold mb-0">{{ neg.nombre }}</p>
                  <p class="text-caption text-medium-emphasis mb-0">
                    {{ neg.tipoNombre || neg.tipo }} · {{ neg.ubicacion }}
                  </p>
                  <p class="text-caption text-medium-emphasis mb-0 text-truncate">
                    {{ neg.descripcion }}
                  </p>

                  <div v-if="neg.promedio_estrellas !== undefined" class="d-flex align-center mt-1">
                    <v-icon size="14" color="amber">mdi-star</v-icon>
                    <span class="text-caption ml-1">
                      {{ Number(neg.promedio_estrellas).toFixed(1) }}
                      ({{ neg.total_resennas }} reseñas)
                    </span>
                  </div>
                </div>

                <v-icon>mdi-chevron-right</v-icon>
              </div>
            </v-card>
          </template>
        </v-col>
      </v-row>
    </div>

    <!-- ============ CONTENIDO NORMAL ============ -->
    <div v-else>
      <div v-if="cargando" class="text-center py-8">
        <v-progress-circular indeterminate color="primary" />
        <p class="mt-2 text-medium-emphasis">Cargando contenido...</p>
      </div>

      <template v-else>

        <!-- Destacadas -->
        <v-row justify="center" class="mt-8">
          <v-col cols="12" md="8" lg="6">
            <div class="d-flex align-center mb-3">
              <v-icon color="amber-darken-2" class="mr-2">mdi-star</v-icon>
              <h2 class="text-h6 font-weight-bold">Publicaciones destacadas</h2>
            </div>

            <div v-if="destacadas.length === 0" class="text-center py-6 text-medium-emphasis">
              Aún no hay publicaciones destacadas.
            </div>

            <div v-else class="destacadas-scroll">
              <v-card
                v-for="pub in destacadas"
                :key="pub.idpublicacion"
                class="destacada-card"
                elevation="2"
                @click="abrirDestacada(pub)"
              >
                <div class="destacada-img d-flex align-center justify-center">
                  <v-img
                    v-if="pub.contenido && pub.contenido.startsWith('data:image')"
                    :src="pub.contenido"
                    cover
                    width="100%"
                    height="100%"
                  />
                  <v-icon v-else size="40" color="white">mdi-image</v-icon>
                </div>
                <v-card-text class="pa-2">
                  <p class="text-caption text-truncate mb-0 font-weight-bold">
                    {{ pub.descripcion }}
                  </p>
                  <div class="d-flex align-center text-caption text-medium-emphasis">
                    <v-icon size="14" color="red">mdi-heart</v-icon>
                    <span class="ml-1">{{ pub.cantidadlikes }}</span>
                  </div>
                </v-card-text>
              </v-card>
            </div>
          </v-col>
        </v-row>

        <!-- Feed -->
        <v-row justify="center" class="mt-6">
          <v-col cols="12" md="8" lg="6">
            <div class="d-flex align-center mb-3">
              <v-icon color="primary" class="mr-2">mdi-newspaper</v-icon>
              <h2 class="text-h6 font-weight-bold">Publicaciones recientes</h2>
            </div>

            <div v-if="publicaciones.length === 0" class="text-center py-8 text-medium-emphasis">
              Aún no hay publicaciones.
            </div>

            <v-card
              v-for="pub in publicaciones"
              :key="pub.idpublicacion"
              class="feed-card mb-4"
              elevation="2"
            >
              <div class="d-flex align-center pa-3">
                <router-link :to="`/negocio/${pub.idnegocio}`" class="text-decoration-none">
                  <v-avatar color="primary" size="40" style="cursor: pointer;">
                    <v-img
                      v-if="getLogoNegocio(pub.idnegocio)"
                      :src="getLogoNegocio(pub.idnegocio)"
                      cover
                    />
                    <v-icon v-else color="white">mdi-store</v-icon>
                  </v-avatar>
                </router-link>

                <router-link
                  :to="`/negocio/${pub.idnegocio}`"
                  class="text-decoration-none ml-3"
                  style="color: inherit; cursor: pointer;"
                >
                  <p class="font-weight-bold mb-0">{{ pub.nombreNegocio || 'Negocio' }}</p>
                  <p class="text-caption text-medium-emphasis mb-0">{{ pub.fechapublicacion }}</p>
                </router-link>
              </div>

              <div class="feed-img d-flex align-center justify-center">
                <v-img
                  v-if="pub.contenido && pub.contenido.startsWith('data:image')"
                  :src="pub.contenido"
                  cover
                  width="100%"
                  height="100%"
                />
                <v-icon v-else size="60" color="white">mdi-image-outline</v-icon>
              </div>

              <div class="d-flex align-center pa-3">
                <v-btn icon variant="text" color="red" @click="darLike(pub)">
                  <v-icon>mdi-heart-outline</v-icon>
                </v-btn>
                <span class="font-weight-bold">{{ pub.likes }}</span>
              </div>

              <v-card-text class="pt-0">
                <p class="mb-1">
                  <span class="font-weight-bold">{{ pub.nombreNegocio }}</span>
                  {{ pub.descripcion }}
                </p>
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>
      </template>
    </div>

    <!-- Modal destacada -->
    <v-dialog v-model="dialog" max-width="600" scrollable>
      <v-card v-if="publicacionSeleccionada" class="rounded-lg">
        <div class="d-flex align-center pa-3">
          <v-avatar color="primary" size="40">
            <v-img
              v-if="getLogoNegocio(publicacionSeleccionada.idnegocio)"
              :src="getLogoNegocio(publicacionSeleccionada.idnegocio)"
              cover
            />
            <v-icon v-else color="white">mdi-store</v-icon>
          </v-avatar>
          <div class="ml-3">
            <p class="font-weight-bold mb-0">
              {{ publicacionSeleccionada.nombreNegocio || 'Publicación destacada' }}
            </p>
            <p class="text-caption text-medium-emphasis mb-0">
              ID: {{ publicacionSeleccionada.idpublicacion }}
            </p>
          </div>
          <v-spacer />
          <v-btn icon variant="text" @click="dialog = false">
            <v-icon>mdi-close</v-icon>
          </v-btn>
        </div>

        <div class="modal-img d-flex align-center justify-center">
          <v-img
            v-if="publicacionSeleccionada.contenido && publicacionSeleccionada.contenido.startsWith('data:image')"
            :src="publicacionSeleccionada.contenido"
            cover
            width="100%"
            height="100%"
          />
          <v-icon v-else size="80" color="white">mdi-image</v-icon>
        </div>

        <v-card-text>
          <p class="text-body-1 mb-2">{{ publicacionSeleccionada.descripcion }}</p>

          <div class="d-flex align-center">
            <v-btn icon variant="text" color="red" @click="darLikeDestacada(publicacionSeleccionada)">
              <v-icon>mdi-heart</v-icon>
            </v-btn>
            <span class="font-weight-bold">
              {{ publicacionSeleccionada.cantidadlikes }} likes
            </span>
          </div>
        </v-card-text>
      </v-card>
    </v-dialog>
  </v-container>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '@/api'

const router = useRouter()

// ============ HOME ============
const dialog = ref<boolean>(false)
const publicacionSeleccionada = ref<any>(null)
const destacadas = ref<any[]>([])
const publicaciones = ref<any[]>([])
const cargando = ref<boolean>(false)

async function cargarTodo() {
  cargando.value = true
  try {
    const [destRes, pubRes] = await Promise.all([
      apiClient.get('/destacadas'),
      apiClient.get('/publicaciones/recientes?limite=20')
    ])
    destacadas.value = destRes.data
    publicaciones.value = pubRes.data
  } catch (e) {
    console.error(e)
  } finally {
    cargando.value = false
  }
}

async function cargarNegociosDisponibles() {
  try {
    const { data } = await apiClient.get('/negocios')
    negociosDisponibles.value = data
  } catch (e) {
    console.error('Error al cargar negocios:', e)
  }
}

onMounted(() => {
  cargarTodo()
  cargarNegociosDisponibles()
})

// ============ ESTADO DE FILTROS ============
const busqueda = ref('')
const mostrarReportes = ref(false)
const mostrarUbicacion = ref(false)
const mostrarPorServicio = ref(false)
const mostrarPorResenna = ref(false)
const mostrarPorFecha = ref(false)

const filtroTipo = ref<string | null>(null)
const filtroUbicacion = ref('')
const filtroServicio = ref<string | null>(null)
const filtroNegocio = ref<string | null>(null)
const filtroFechaInicio = ref('')
const filtroFechaFin = ref('')

const resultadosBusqueda = ref<any[]>([])
const modoValorados = ref(false)
const modoResenna = ref(false)
const modoPromocion = ref(false)

// ⬇️ NUEVA: indica que hay una búsqueda activa (por filtros o texto)
const busquedaActiva = ref(false)

// Listas
const tiposDisponibles = ref([
  { id: 'Restaurant', nombre: 'Restaurant' },
  { id: 'Comida China', nombre: 'Comida China' },
  { id: 'Comida Italiana', nombre: 'Comida Italiana' },
  { id: 'Comida Japonesa', nombre: 'Comida Japonesa' },
  { id: 'Decoracion', nombre: 'Decoración' },
  { id: 'Educacion', nombre: 'Educación' },
  { id: 'Entretenimiento', nombre: 'Entretenimiento' },
  { id: 'Joyeria', nombre: 'Joyería' },
  { id: 'Limpieza', nombre: 'Limpieza' },
  { id: 'Tienda Ropa', nombre: 'Tienda Ropa' },
  { id: 'Venta alimentos', nombre: 'Venta de alimentos' }
])

const serviciosDisponibles = ref([
  { id: 'S003', nombre: 'Domicilio' },
  { id: 'S004', nombre: 'Reserva' },
  { id: 'S005', nombre: 'Para eventos' },
  { id: 'S006', nombre: 'Clases particulares' },
  { id: 'S007', nombre: 'Atencion en el local' },
  { id: 'S008', nombre: 'Confeccion de prensa' }
])

const negociosDisponibles = ref<any[]>([])

// ============ LOOKUP DE LOGOS POR NEGOCIO ============
// Mapa idnegocio → logo, para pintar el logo del negocio en el feed de publicaciones
const logosPorNegocio = computed(() => {
  const map: Record<string, string> = {}
  for (const n of negociosDisponibles.value) {
    if (n?.idnegocio && n?.logo) map[n.idnegocio] = n.logo
  }
  return map
})

function getLogoNegocio(idnegocio: string): string {
  if (!idnegocio) return ''
  return logosPorNegocio.value[idnegocio] || ''
}

// ============ COMPUTED ============
const hayFiltros = computed(() => {
  return (
    !!filtroTipo.value ||
    (filtroUbicacion.value && filtroUbicacion.value.trim() !== '') ||
    modoValorados.value ||
    !!filtroServicio.value ||
    !!filtroNegocio.value ||
    (!!filtroFechaInicio.value && !!filtroFechaFin.value)
  )
})

const hayResultados = computed(() => {
  return (
    busquedaActiva.value ||
    (busqueda.value && busqueda.value.trim() !== '') ||
    hayFiltros.value ||
    modoResenna.value ||
    modoPromocion.value
  )
})

const tituloResultados = computed(() => {
  if (modoResenna.value) return 'Reseñas por negocio'
  if (modoPromocion.value) return 'Promociones por fecha'
  if (modoValorados.value) {
    return 'Negocios mejor valorados / con reseñas'
  }
  if (busqueda.value) return `Resultados para "${busqueda.value}"`
  if (filtroServicio.value) return 'Negocios con servicio seleccionado'
  if (filtroTipo.value) return `Negocios de tipo "${filtroTipo.value}"`
  if (filtroUbicacion.value) return `Negocios en "${filtroUbicacion.value}"`
  return 'Resultados'
})

const iconoResultados = computed(() => {
  if (modoResenna.value) return 'mdi-comment-text-multiple'
  if (modoPromocion.value) return 'mdi-sale'
  if (modoValorados.value) return 'mdi-trophy'
  return 'mdi-magnify'
})

// ============ RESETEAR MODOS ============
function resetearModos() {
  modoValorados.value = false
  modoResenna.value = false
  modoPromocion.value = false
}

// ============ FILTROS ============
async function filtrarPorTipo(tipo: string) {
  if (filtroTipo.value === tipo) {
    filtroTipo.value = null
    resultadosBusqueda.value = []
    busquedaActiva.value = false
    return
  }

  resetearModos()
  filtroTipo.value = tipo
  filtroUbicacion.value = ''
  filtroServicio.value = null
  filtroNegocio.value = null
  filtroFechaInicio.value = ''
  filtroFechaFin.value = ''
  busqueda.value = ''
  cargando.value = true
  busquedaActiva.value = true

  try {
    const { data } = await apiClient.get(`/reportes/negocios-por-tipo/${encodeURIComponent(tipo)}`)
    resultadosBusqueda.value = data
  } catch (e) {
    console.error('Error:', e)
    resultadosBusqueda.value = []
  } finally {
    cargando.value = false
  }
}

async function filtrarPorUbicacion() {
  if (!filtroUbicacion.value || filtroUbicacion.value.trim() === '') return

  resetearModos()
  filtroTipo.value = null
  filtroServicio.value = null
  filtroNegocio.value = null
  filtroFechaInicio.value = ''
  filtroFechaFin.value = ''
  busqueda.value = ''
  cargando.value = true
  busquedaActiva.value = true

  try {
    const { data } = await apiClient.get('/reportes/negocios-por-ubicacion', {
      params: { q: filtroUbicacion.value }
    })
    resultadosBusqueda.value = data
  } catch (e) {
    console.error('Error:', e)
    resultadosBusqueda.value = []
  } finally {
    cargando.value = false
  }
}

async function filtrarPorServicio() {
  if (!filtroServicio.value) return

  resetearModos()
  filtroTipo.value = null
  filtroUbicacion.value = ''
  filtroNegocio.value = null
  filtroFechaInicio.value = ''
  filtroFechaFin.value = ''
  busqueda.value = ''
  cargando.value = true
  busquedaActiva.value = true

  try {
    const { data } = await apiClient.get(`/reportes/negocios-por-servicio/${encodeURIComponent(filtroServicio.value)}`)
    resultadosBusqueda.value = data
  } catch (e) {
    console.error('Error:', e)
    resultadosBusqueda.value = []
  } finally {
    cargando.value = false
  }
}

async function buscarMejorValorados() {
  resetearModos()
  modoValorados.value = true
  filtroTipo.value = null
  filtroUbicacion.value = ''
  filtroServicio.value = null
  filtroNegocio.value = null
  filtroFechaInicio.value = ''
  filtroFechaFin.value = ''
  busqueda.value = ''
  cargando.value = true
  busquedaActiva.value = true

  try {
    const { data } = await apiClient.get('/reportes/negocios-mas-valorados?limite=10')
    resultadosBusqueda.value = data
  } catch (e) {
    console.error('Error:', e)
    resultadosBusqueda.value = []
  } finally {
    cargando.value = false
  }
}

async function buscarConResennas() {
  resetearModos()
  filtroTipo.value = null
  filtroUbicacion.value = ''
  filtroServicio.value = null
  filtroNegocio.value = null
  filtroFechaInicio.value = ''
  filtroFechaFin.value = ''
  busqueda.value = ''
  cargando.value = true
  busquedaActiva.value = true

  try {
    const { data } = await apiClient.get('/reportes/negocios-con-resennas')
    resultadosBusqueda.value = data
  } catch (e) {
    console.error('Error:', e)
    resultadosBusqueda.value = []
  } finally {
    cargando.value = false
  }
}

async function buscarResennasPorNegocio() {
  if (!filtroNegocio.value) return

  resetearModos()
  modoResenna.value = true
  filtroTipo.value = null
  filtroUbicacion.value = ''
  filtroServicio.value = null
  filtroFechaInicio.value = ''
  filtroFechaFin.value = ''
  busqueda.value = ''
  cargando.value = true
  busquedaActiva.value = true

  try {
    const { data } = await apiClient.get(`/reportes/resennas-por-negocio/${encodeURIComponent(filtroNegocio.value)}`)
    resultadosBusqueda.value = data
  } catch (e) {
    console.error('Error:', e)
    resultadosBusqueda.value = []
  } finally {
    cargando.value = false
  }
}

async function buscarPromocionesPorFecha() {
  if (!filtroFechaInicio.value || !filtroFechaFin.value) {
    alert('Debes elegir ambas fechas')
    return
  }

  if (filtroFechaInicio.value < hoy.value) {
    alert('La fecha de inicio no puede ser anterior a hoy')
    return
  }

  if (filtroFechaFin.value < filtroFechaInicio.value) {
    alert('La fecha fin debe ser posterior o igual al inicio')
    return
  }

  resetearModos()
  modoPromocion.value = true
  filtroTipo.value = null
  filtroUbicacion.value = ''
  filtroServicio.value = null
  filtroNegocio.value = null
  busqueda.value = ''
  cargando.value = true
  busquedaActiva.value = true

  try {
    const { data } = await apiClient.get('/reportes/promociones-entre-fechas', {
      params: {
        inicio: filtroFechaInicio.value,
        fin: filtroFechaFin.value
      }
    })
    resultadosBusqueda.value = data
  } catch (e) {
    console.error('Error:', e)
    resultadosBusqueda.value = []
  } finally {
    cargando.value = false
  }
}

function limpiarFiltros() {
  filtroTipo.value = null
  filtroUbicacion.value = ''
  filtroServicio.value = null
  filtroNegocio.value = null
  filtroFechaInicio.value = ''
  filtroFechaFin.value = ''
  resultadosBusqueda.value = []
  resetearModos()
  busquedaActiva.value = false
  mostrarUbicacion.value = false
  mostrarPorServicio.value = false
  mostrarPorResenna.value = false
  mostrarPorFecha.value = false
  busqueda.value = ''
}

// Búsqueda por texto (debounce)
let timeoutBusqueda: any = null
watch(busqueda, (nuevo) => {
  if (timeoutBusqueda) clearTimeout(timeoutBusqueda)

  const texto = (nuevo || '').trim()
  if (texto === '') {
    if (!hayFiltros.value) {
      resultadosBusqueda.value = []
      busquedaActiva.value = false
    }
    return
  }

  resetearModos()
  busquedaActiva.value = true
  timeoutBusqueda = setTimeout(async () => {
    cargando.value = true
    try {
      const { data } = await apiClient.get('/negocios/buscar', {
        params: { q: texto }
      })
      resultadosBusqueda.value = data
    } catch (e) {
      console.error(e)
      resultadosBusqueda.value = []
    } finally {
      cargando.value = false
    }
  }, 300)
})

function irAlNegocio(idnegocio: string) {
  router.push(`/negocio/${idnegocio}`)
}

// ============ MODAL ============
function abrirDestacada(pub: any) {
  publicacionSeleccionada.value = pub
  dialog.value = true
}

// ============ LIKES ============
async function darLikeDestacada(pub: any) {
  try {
    const { data } = await apiClient.post(`/publicaciones/${pub.idpublicacion}/like`)
    if (data.exito) {
      pub.cantidadlikes = data.likes
      const enFeed = publicaciones.value.find(p => p.idpublicacion === pub.idpublicacion)
      if (enFeed) enFeed.likes = data.likes
    }
  } catch (e) {
    console.error(e)
  }
}

async function darLike(pub: any) {
  try {
    const { data } = await apiClient.post(`/publicaciones/${pub.idpublicacion}/like`)
    if (data.exito) {
      pub.likes = data.likes
      const enDest = destacadas.value.find(d => d.idpublicacion === pub.idpublicacion)
      if (enDest) enDest.cantidadlikes = data.likes
    }
  } catch (e) {
    console.error(e)
  }
}

function validarFechaNoPasada(v: string): boolean | string {
  if (!v) return true
  if (v < hoy.value) return 'La fecha no puede ser anterior a hoy'
  return true
}

function validarFechaFinMayorInicio(v: string): boolean | string {
  if (!v || !filtroFechaInicio.value) return true
  if (v < filtroFechaInicio.value) return 'La fecha fin debe ser posterior al inicio'
  return true
}

function validarFechaCompleta(v: string): boolean | string {
  if (!v) return true

  const regexIso = /^\d{4}-\d{2}-\d{2}$/
  if (!regexIso.test(v)) {
    return 'Formato de fecha inválido (usa AAAA-MM-DD)'
  }

  const anio = parseInt(v.split('-')[0])
  if (anio < 1900 || anio > 2100) {
    return 'El año no es válido'
  }

  return true
}

const hoy = computed(() => {
  return new Date().toISOString().slice(0, 10)
})

// ============ CERRAR SESIÓN ============
function cerrarSesion() {
  localStorage.removeItem('usuario')
  router.push('/login')
}
</script>

<style scoped>
.btnAtras { background-color: #4C1D95; color: #FFFFFF; }

.home-container {
  max-width: 100%;
  padding-bottom: 80px;
}

.destacadas-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
  scroll-behavior: smooth;
}

.destacadas-scroll::-webkit-scrollbar { height: 6px; }
.destacadas-scroll::-webkit-scrollbar-thumb { background: #ccc; border-radius: 3px; }

.destacada-card {
  min-width: 160px;
  max-width: 160px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
}

.destacada-img {
  height: 100px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  overflow: hidden;
}

.feed-card { border-radius: 12px; overflow: hidden; }

.feed-img {
  height: 500px;
  background: linear-gradient(135deg, #f093fb, #f5576c);
  overflow: hidden;
}

.modal-img {
  height: 300px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  overflow: hidden;
}
</style>