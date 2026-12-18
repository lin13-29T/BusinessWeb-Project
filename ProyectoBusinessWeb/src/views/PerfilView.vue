<template>
  <v-container class="cont-card fill-height position-relative" fluid>

    <!-- Botón Atrás -->
    <v-btn
      class="btnAtras"
      icon
      style="position: absolute; top: 16px; left: 26px; z-index: 1;"
      @click="router.push('/')"
    >
      <v-icon>mdi-arrow-left</v-icon>
    </v-btn>

    <!-- 🔄 Cargando -->
    <div v-if="cargando" class="text-center py-16">
      <v-progress-circular indeterminate color="primary" size="64" />
      <p class="mt-4 text-medium-emphasis">Cargando perfil...</p>
    </div>

    <!-- ❌ Error -->
    <v-alert v-else-if="error" type="error" variant="tonal" class="ma-8">
      {{ error }}
    </v-alert>

    <!-- ✅ Contenido -->
    <v-row v-else align="center" justify="center" class="fill-height">
      <v-col cols="12" md="9" lg="7">
        <v-card class="tarjeta pa-4">

          <!-- 🔹 CABECERA -->
          <div class="datos d-flex align-center mb-4">
            <v-avatar size="90" class="avatar-usuario">
              <v-icon size="60" color="white">mdi-account</v-icon>
            </v-avatar>

            <div class="ml-6 flex-grow-1">
              <h2 class="text-h5 font-weight-bold mb-1">
                {{ usuario.nombreusuario }}
              </h2>
              <p class="text-body-2 text-medium-emphasis mb-1">
                {{ usuario.correo }}
              </p>
              <v-chip
                :color="usuario.tipousuario === 'Negociante' ? 'deep-purple' : 'primary'"
                size="small"
                variant="tonal"
                class="mt-1"
              >
                <v-icon start size="14">
                  {{ usuario.tipousuario === 'Negociante' ? 'mdi-store' : 'mdi-account' }}
                </v-icon>
                {{ usuario.tipousuario }}
              </v-chip>
            </div>

            <v-btn
              v-if="usuario.tipousuario === 'Negociante'"
              class="mr-4"
              color="deep-purple"
              @click="abrirDialogoNegocio()"
            >
              <v-icon class="mr-1">mdi-plus</v-icon>
              Nuevo Negocio
            </v-btn>

            <v-btn color="error" variant="tonal" @click="cerrarSesion">
              <v-icon class="mr-1">mdi-logout</v-icon>
              Salir
            </v-btn>
          </div>

          <!-- 🔹 TABS -->
          <v-tabs v-model="tabActiva" color="primary" align-tabs="center" class="mb-4">
            <v-tab value="resenas">
              <v-icon class="mr-2">mdi-comment-text</v-icon>
              Mis reseñas
            </v-tab>
            <v-tab value="negocios" v-if="usuario.tipousuario === 'Negociante'">
              <v-icon class="mr-2">mdi-store</v-icon>
              Mis negocios
            </v-tab>
            <v-tab value="publicaciones" v-if="usuario.tipousuario === 'Negociante'">
              <v-icon class="mr-2">mdi-newspaper</v-icon>
              Mis publicaciones
            </v-tab>
          </v-tabs>

          <!-- 🔹 CONTENIDO -->
          <v-window v-model="tabActiva">

            <!-- ============ RESEÑAS ============ -->
            <v-window-item value="resenas">
              <div v-if="resenas.length === 0" class="text-center py-8 text-medium-emphasis">
                Aún no has escrito ninguna reseña.
              </div>
              <div v-else>
                <v-card
                  v-for="res in resenas"
                  :key="res.id"
                  class="mb-3"
                  elevation="1"
                >
                  <div class="pa-3">
                    <div class="d-flex align-center mb-2">
                      <v-avatar color="deep-purple" size="36">
                        <v-icon color="white" size="20">mdi-store</v-icon>
                      </v-avatar>
                      <div class="ml-3 flex-grow-1">
                        <p class="font-weight-bold mb-0">{{ res.nombreNegocio }}</p>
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

                      <!-- Botones de editar/eliminar -->
                      <div>
                        <v-btn
                          icon
                          size="small"
                          variant="text"
                          color="primary"
                          @click="abrirDialogoResenna(res)"
                        >
                          <v-icon size="18">mdi-pencil</v-icon>
                        </v-btn>
                        <v-btn
                          icon
                          size="small"
                          variant="text"
                          color="error"
                          @click="confirmarEliminar('resenna', res)"
                        >
                          <v-icon size="18">mdi-delete</v-icon>
                        </v-btn>
                      </div>
                    </div>
                    <p class="text-body-2 mb-0">{{ res.opinion }}</p>
                  </div>
                </v-card>
              </div>
            </v-window-item>

            <!-- ============ NEGOCIOS ============ -->
            <v-window-item value="negocios">
              <div v-if="misNegocios.length === 0" class="text-center py-8 text-medium-emphasis">
                Aún no has creado ningún negocio.
              </div>
              <div v-else class="grid-negocios">
                <v-card
                  v-for="neg in misNegocios"
                  :key="neg.idnegocio"
                  class="negocio-card"
                  elevation="1"
                >
                  <div
                    class="negocio-img d-flex align-center justify-center"
                    @click="router.push(`/negocio/${neg.idnegocio}`)"
                    style="cursor: pointer;"
                  >
                    <v-img v-if="neg.logo" :src="neg.logo" cover width="100%" height="100%" />
                    <v-icon v-else size="40" color="white">mdi-store</v-icon>
                  </div>
                  <v-card-text class="pa-3">
                    <p class="font-weight-bold mb-1 text-truncate">
                      {{ neg.nombre }}
                    </p>
                    <p class="text-caption text-medium-emphasis mb-2 text-truncate">
                      {{ neg.tipoNombre }}
                    </p>

                    <div class="d-flex justify-end ga-1">
                      <v-btn icon size="small" variant="text" color="primary" @click="abrirDialogoNegocio(neg)">
                        <v-icon size="18">mdi-pencil</v-icon>
                      </v-btn>
                      <v-btn icon size="small" variant="text" color="error" @click="confirmarEliminar('negocio', neg)">
                        <v-icon size="18">mdi-delete</v-icon>
                      </v-btn>
                    </div>
                  </v-card-text>
                </v-card>
              </div>
            </v-window-item>

            <!-- ============ PUBLICACIONES ============ -->
            <v-window-item value="publicaciones">
              <div v-if="misPublicaciones.length === 0" class="text-center py-8 text-medium-emphasis">
                Aún no has publicado nada.
              </div>
              <div v-else class="grid-feed">
                <div
                  v-for="pub in misPublicaciones"
                  :key="pub.idpublicacion"
                  class="grid-item"
                >
                  <div class="grid-img d-flex align-center justify-center">
                    <v-icon size="40" color="white">mdi-image</v-icon>
                  </div>
                  <div class="grid-overlay d-flex align-center justify-center">
                    <v-icon color="white" class="mr-2">mdi-heart</v-icon>
                    <span class="text-white font-weight-bold">{{ pub.likes }}</span>
                  </div>
                </div>
              </div>
            </v-window-item>

          </v-window>

        </v-card>
      </v-col>
    </v-row>

    <!-- 🪟 DIÁLOGO: Crear/Editar negocio -->
    <v-dialog v-model="dialogNegocio" max-width="500">
      <v-card>
        <v-card-title>
          {{ editandoNegocio ? 'Editar negocio' : 'Nuevo negocio' }}
        </v-card-title>

        <v-card-text>
          <v-text-field v-model="formNegocio.nombre" label="Nombre" variant="outlined" class="mb-2" />
          <v-textarea v-model="formNegocio.descripcion" label="Descripción" variant="outlined" rows="2" class="mb-2" />
          <v-select
            v-model="formNegocio.tipo"
            :items="tiposNegocio"
            item-title="nombre"
            item-value="id"
            label="Tipo de negocio"
            variant="outlined"
            class="mb-2"
          />
          <v-text-field v-model="formNegocio.ubicacion" label="Ubicación" variant="outlined" class="mb-2" />

          <div class="logo-upload mt-4">
            <p class="font-weight-bold mb-2">Logo del negocio</p>
            <div class="d-flex align-center">
              <v-avatar size="80" rounded class="logo-preview mr-4">
                <v-img v-if="formNegocio.logo" :src="formNegocio.logo" cover />
                <v-icon v-else size="40" color="white">mdi-store</v-icon>
              </v-avatar>
              <div>
                <v-btn color="primary" variant="tonal" size="small" @click="seleccionarArchivo">
                  <v-icon class="mr-1">mdi-upload</v-icon>
                  Subir imagen
                </v-btn>
                <v-btn
                  v-if="formNegocio.logo"
                  color="error"
                  variant="text"
                  size="small"
                  class="ml-2"
                  @click="formNegocio.logo = ''"
                >
                  Quitar
                </v-btn>
                <input ref="fileInput" type="file" accept="image/*" style="display: none;" @change="onFileChange" />
                <p class="text-caption text-medium-emphasis mt-2 mb-0">Máx. 500KB · JPG, PNG</p>
              </div>
            </div>
          </div>
        </v-card-text>

        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogNegocio = false">Cancelar</v-btn>
          <v-btn color="deep-purple" @click="guardarNegocio">Guardar</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- 🪟 DIÁLOGO: Editar reseña -->
    <v-dialog v-model="dialogResenna" max-width="500">
      <v-card class="crearResena">
        <v-card-title>Editar reseña</v-card-title>
        <v-card-text>
          <p class="font-weight-bold mb-2">Tu puntuación</p>
          <div class="d-flex justify-center mb-4">
            <v-icon
              v-for="n in 5"
              :key="n"
              size="40"
              :color="n <= formResenna.cantidadestrellas ? 'amber' : 'grey-lighten-2'"
              style="cursor: pointer;"
              @click="formResenna.cantidadestrellas = n"
            >
              mdi-star
            </v-icon>
          </div>

          <v-textarea v-model="formResenna.opinion" label="Tu opinión" variant="outlined" rows="3" />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogResenna = false">Cancelar</v-btn>
          <v-btn color="primary" @click="guardarResenna">Guardar</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- 🪟 DIÁLOGO: Confirmar eliminación -->
    <v-dialog v-model="dialogEliminar" max-width="400">
      <v-card>
        <v-card-title>Confirmar eliminación</v-card-title>
        <v-card-text>
          ¿Seguro que quieres eliminar
          <strong>{{ elementoAEliminar?.nombre || elementoAEliminar?.opinion }}</strong>?
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogEliminar = false">Cancelar</v-btn>
          <v-btn color="error" @click="eliminarConfirmado">Eliminar</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- 🪟 DIÁLOGO: Mensajes (éxito / error) -->
<v-dialog v-model="dialogMensaje" max-width="420">
  <v-card :class="tipoMensaje === 'error' ? 'dialog-error' : 'dialog-exito'">
    <v-card-title class="d-flex align-center">
      <v-icon
        :color="tipoMensaje === 'error' ? 'error' : 'success'"
        class="mr-2"
      >
        {{ tipoMensaje === 'error' ? 'mdi-alert-circle' : 'mdi-check-circle' }}
      </v-icon>
      {{ tipoMensaje === 'error' ? 'Error' : 'Éxito' }}
    </v-card-title>

    <v-card-text class="text-body-1">
      {{ mensaje }}
    </v-card-text>

    <v-card-actions>
      <v-spacer />
      <v-btn
        :color="tipoMensaje === 'error' ? 'error' : 'success'"
        variant="tonal"
        @click="dialogMensaje = false"
      >
        Aceptar
      </v-btn>
    </v-card-actions>
  </v-card>
</v-dialog>

  </v-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '@/api'

const router = useRouter()

const tabActiva = ref<string>('resenas')

// 👤 Datos del usuario logueado
const usuario = ref<any>({
  nombreusuario: '',
  correo: '',
  tipousuario: ''
})

// Tipos de negocio
const tiposNegocio = ref([
  { id: 'Comida China', nombre: 'Comida China' },
  { id: 'Comida Italiana', nombre: 'Comida Italiana' },
  { id: 'Comida Japonesa', nombre: 'Comida Japonesa' },
  { id: 'Decoracion', nombre: 'Decoracion' },
  { id: 'Educacion', nombre: 'Educacion' },
  { id: 'Entretenimiento', nombre: 'Entretenimiento' },
  { id: 'Joyeria', nombre: 'Joyeria' },
  { id: 'Limpieza', nombre: 'Limpieza' },
  { id: 'Restaurant', nombre: 'Restaurant' },
  { id: 'Tienda Ropa', nombre: 'Tienda Ropa' },
  { id: 'Venta alimentos', nombre: 'Venta alimentos' }
])

const resenas = ref<any[]>([])
const misNegocios = ref<any[]>([])
const misPublicaciones = ref<any[]>([])

const cargando = ref<boolean>(false)
const error = ref<string>('')

// ============ ESTADO DE DIÁLOGOS ============
const dialogNegocio = ref(false)
const dialogResenna = ref(false)
const dialogEliminar = ref(false)

const editandoNegocio = ref(false)
const editandoResenna = ref(false)

const formNegocio = ref<any>({
  idnegocio: '',
  nombre: '',
  descripcion: '',
  tipo: '',
  ubicacion: '',
  logo: ''
})

const formResenna = ref<any>({
  id: '',
  opinion: '',
  cantidadestrellas: 5
})

const elementoAEliminar = ref<any>(null)
const tipoAEliminar = ref<string>('')

// ============ DIÁLOGO DE MENSAJES ============
const dialogMensaje = ref(false)
const mensaje = ref('')
const tipoMensaje = ref<'error' | 'exito'>('error')

function mostrarMensaje(texto: string, tipo: 'error' | 'exito' = 'error') {
  mensaje.value = texto
  tipoMensaje.value = tipo
  dialogMensaje.value = true
}

// ============ SUBIDA DE ARCHIVO ============
const fileInput = ref<any>(null)

function seleccionarArchivo() {
  fileInput.value?.click()
}

function onFileChange(event: any) {
  const file = event.target.files?.[0]
  if (!file) return

  if (file.size > 500 * 1024) {
    alert('La imagen es muy grande. Máximo 500KB.')
    return
  }

  if (!file.type.startsWith('image/')) {
    alert('El archivo debe ser una imagen.')
    return
  }

  const reader = new FileReader()
  reader.onload = (e: any) => {
    formNegocio.value.logo = e.target.result
  }
  reader.readAsDataURL(file)
}

// ============ CARGA DESDE BACKEND ============
async function cargarPerfil() {
  const stored = localStorage.getItem('usuario')
  if (!stored) {
    router.push('/login')
    return
  }

  const user = JSON.parse(stored)
  usuario.value = user

  cargando.value = true
  error.value = ''

  try {
    const nombre = user.nombreusuario

    const resRes = await apiClient.get(`/usuarios/${nombre}/resennas`)
    resenas.value = resRes.data

    if (user.tipousuario === 'Negociante') {
      const [negRes, pubRes] = await Promise.all([
        apiClient.get(`/usuarios/${nombre}/negocios`),
        apiClient.get(`/usuarios/${nombre}/publicaciones`)
      ])
      misNegocios.value = negRes.data
      misPublicaciones.value = pubRes.data
      tabActiva.value = 'negocios'
    }
  } catch (e: any) {
    console.error(e)
    error.value = 'Error al cargar el perfil'
  } finally {
    cargando.value = false
  }
}

async function recargarNegocios() {
  const stored = localStorage.getItem('usuario')
  if (!stored) return
  const user = JSON.parse(stored)
  try {
    const { data } = await apiClient.get(`/usuarios/${user.nombreusuario}/negocios`)
    misNegocios.value = data
  } catch (e) {
    console.error('Error al recargar negocios:', e)
  }
}

async function recargarResenas() {
  const stored = localStorage.getItem('usuario')
  if (!stored) return
  const user = JSON.parse(stored)
  try {
    const { data } = await apiClient.get(`/usuarios/${user.nombreusuario}/resennas`)
    resenas.value = data
  } catch (e) {
    console.error('Error al recargar reseñas:', e)
  }
}

onMounted(cargarPerfil)

function cerrarSesion() {
  localStorage.removeItem('usuario')
  router.push('/login')
}

// ============ UTILIDADES ============
function obtenerNombreTipo(idTipo: string) {
  const tipo = tiposNegocio.value.find(t => t.id === idTipo)
  return tipo ? tipo.nombre : idTipo
}

// ============ NEGOCIOS CRUD ============
function abrirDialogoNegocio(neg?: any) {
  if (neg) {
    editandoNegocio.value = true
    formNegocio.value = { ...neg }
  } else {
    editandoNegocio.value = false
    formNegocio.value = {
      idnegocio: '',
      nombre: '',
      descripcion: '',
      tipo: '',
      ubicacion: '',
      logo: ''
    }
  }
  dialogNegocio.value = true
}

async function guardarNegocio() {
  const stored = localStorage.getItem('usuario')
  if (!stored) return
  const user = JSON.parse(stored)

  // Validación cliente (feedback inmediato, sin ir al servidor)
  if (!formNegocio.value.nombre?.trim()) {
    mostrarMensaje('El nombre del negocio es obligatorio.', 'error')
    return
  }
  if (!formNegocio.value.tipo) {
    mostrarMensaje('Debes elegir un tipo de negocio.', 'error')
    return
  }
  if (!formNegocio.value.ubicacion?.trim()) {
    mostrarMensaje('La ubicación es obligatoria.', 'error')
    return
  }

  try {
    if (editandoNegocio.value) {
      await apiClient.put(`/negocios/${formNegocio.value.idnegocio}`, {
        nombre: formNegocio.value.nombre,
        descripcion: formNegocio.value.descripcion,
        logo: formNegocio.value.logo || '',
        tipo: formNegocio.value.tipo,
        ubicacion: formNegocio.value.ubicacion,
        cuentaadmin: user.nombreusuario
      })
    } else {
      await apiClient.post('/negocios', {
        nombre: formNegocio.value.nombre,
        descripcion: formNegocio.value.descripcion,
        logo: formNegocio.value.logo || '',
        tipo: formNegocio.value.tipo,
        ubicacion: formNegocio.value.ubicacion,
        cuentaadmin: user.nombreusuario
      })
    }

    dialogNegocio.value = false
    mostrarMensaje(
      editandoNegocio.value ? 'Negocio actualizado correctamente.' : 'Negocio creado correctamente.',
      'exito'
    )
    await recargarNegocios()
  } catch (err: any) {
    console.error('Error al guardar negocio:', err)
    mostrarMensaje(err.message || 'No se pudo guardar el negocio.', 'error')
  }
}

// ============ RESEÑAS CRUD ============
function abrirDialogoResenna(res: any) {
  editandoResenna.value = true
  formResenna.value = {
    id: res.id,
    opinion: res.opinion,
    cantidadestrellas: res.cantidadestrellas
  }
  dialogResenna.value = true
}

async function guardarResenna() {
  if (!formResenna.value.opinion?.trim()) {
    mostrarMensaje('Debes escribir una opinión.', 'error')
    return
  }

  try {
    await apiClient.put(`/resennas/${formResenna.value.id}`, {
      opinion: formResenna.value.opinion,
      cantidadestrellas: formResenna.value.cantidadestrellas
    })
    dialogResenna.value = false
    mostrarMensaje('Reseña actualizada correctamente.', 'exito')
    await recargarResenas()
  } catch (err: any) {
    console.error('Error al guardar reseña:', err)
    mostrarMensaje(err.message || 'No se pudo guardar la reseña.', 'error')
  }
}

// ============ ELIMINAR ============
function confirmarEliminar(tipo: string, elemento: any) {
  tipoAEliminar.value = tipo
  elementoAEliminar.value = elemento
  dialogEliminar.value = true
}

async function eliminarConfirmado() {
  try {
    if (tipoAEliminar.value === 'negocio') {
      await apiClient.delete(`/negocios/${elementoAEliminar.value.idnegocio}`)
      await recargarNegocios()
    } else if (tipoAEliminar.value === 'resenna') {
      await apiClient.delete(`/resennas/${elementoAEliminar.value.id}`)
      await recargarResenas()
    }
    dialogEliminar.value = false
    elementoAEliminar.value = null
    mostrarMensaje('Elemento eliminado correctamente.', 'exito')
  } catch (err: any) {
    console.error('Error al eliminar:', err)
    mostrarMensaje(err.message || 'No se pudo eliminar el elemento.', 'error')
    dialogEliminar.value = false
    elementoAEliminar.value = null
  }
}

const totalResenas = computed(() => resenas.value.length)
</script>

<style scoped>
.btnAtras { background-color: #4C1D95; color: #FFFFFF; }

.tarjeta { background-color: #FFFFFF; width: 100%; border-radius: 12px; }
.avatar-usuario { background: linear-gradient(135deg, #667eea, #764ba2); flex-shrink: 0; }

.grid-feed { display: grid; grid-template-columns: repeat(3, 1fr); gap: 4px; }
.grid-item { position: relative; aspect-ratio: 1 / 1; overflow: hidden; cursor: pointer; border-radius: 4px; }
.grid-img { width: 100%; height: 100%; background: linear-gradient(135deg, #f093fb, #f5576c); }
.grid-overlay { position: absolute; inset: 0; background: rgba(0, 0, 0, 0.4); opacity: 0; transition: opacity 0.2s; }
.grid-item:hover .grid-overlay { opacity: 1; }

.grid-negocios { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.negocio-card { border-radius: 10px; overflow: hidden; transition: transform 0.2s; }
.negocio-card:hover { transform: translateY(-3px); }
.negocio-img { height: 100px; background: linear-gradient(135deg, #667eea, #764ba2); overflow: hidden; }

.logo-preview { background: linear-gradient(135deg, #667eea, #764ba2); overflow: hidden; border: 2px solid #ddd; flex-shrink: 0; }
.logo-upload { border: 2px dashed #ddd; border-radius: 12px; padding: 16px; background: #fafafa; }

.crearResena { background-color: #EDE9FE; }

.dialog-error {
  background-color: #FEF2F2;  /* rojo muy claro */
  border-left: 6px solid #DC2626;
}

.dialog-exito {
  background-color: #F0FDF4;  /* verde muy claro */
  border-left: 6px solid #16A34A;
}
</style>