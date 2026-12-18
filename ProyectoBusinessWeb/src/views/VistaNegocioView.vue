<template>
  <v-container class="cont-card fill-height position-relative" fluid>

    <v-btn
      class="btnAtras"
      icon
      style="position: absolute; top: 16px; left: 26px; z-index: 1;"
      @click="router.push('/')"
    >
      <v-icon>mdi-arrow-left</v-icon>
    </v-btn>

    <div v-if="cargando" class="text-center py-16">
      <v-progress-circular indeterminate color="primary" size="64" />
      <p class="mt-4 text-medium-emphasis">Cargando negocio...</p>
    </div>

    <v-alert v-else-if="error" type="error" variant="tonal" class="ma-8">
      {{ error }}
    </v-alert>

    <v-row v-else align="center" justify="center" class="fill-height">
      <v-col cols="12" md="9" lg="7">
        <v-card class="tarjeta pa-4">

          <!-- CABECERA -->
          <div class="datos d-flex align-center mb-4">
            <v-avatar size="90" class="logo-negocio">
              <v-img v-if="negocio.logo" :src="negocio.logo" cover />
              <v-icon v-else size="60" color="white">mdi-store</v-icon>
            </v-avatar>

            <div class="ml-6 flex-grow-1">
              <h2 class="text-h5 font-weight-bold mb-1">{{ negocio.nombre }}</h2>
              <p class="text-body-2 text-medium-emphasis mb-1">
                @{{ negocio.cuentaadmin }} · {{ negocio.tipoNombre }}
              </p>
              <p class="text-body-2 text-medium-emphasis mb-2">
                <v-icon size="16" class="mr-1">mdi-map-marker</v-icon>
                {{ negocio.ubicacion }}
              </p>

              <div class="d-flex align-center">
                <v-icon
                  v-for="n in 5"
                  :key="n"
                  size="18"
                  :color="n <= Math.round(promedioEstrellas) ? 'amber' : 'grey-lighten-2'"
                >
                  mdi-star
                </v-icon>
                <span class="text-body-2 ml-2">
                  {{ promedioEstrellas.toFixed(1) }} ({{ totalResenas }} reseñas)
                </span>
              </div>
            </div>

            <v-chip v-if="esAdminDelNegocio" color="deep-purple" variant="tonal" size="small">
              <v-icon start size="14">mdi-crown</v-icon>
              Eres el admin
            </v-chip>
          </div>

          <!-- TABS -->
          <v-tabs v-model="tabActiva" color="primary" align-tabs="center" class="mb-4">
            <v-tab value="publicaciones">
              <v-icon class="mr-2">mdi-grid</v-icon>
              Publicaciones
            </v-tab>
            <v-tab value="productos">
              <v-icon class="mr-2">mdi-shopping</v-icon>
              Productos
            </v-tab>
            <v-tab value="servicios">
              <v-icon class="mr-2">mdi-tools</v-icon>
              Servicios
            </v-tab>
            <v-tab value="promociones">
              <v-icon class="mr-2">mdi-sale</v-icon>
              Promociones
            </v-tab>
            <v-tab value="resenas">
              <v-icon class="mr-2">mdi-comment-text</v-icon>
              Reseñas
            </v-tab>
          </v-tabs>

          <v-window v-model="tabActiva">

            <!-- PUBLICACIONES -->
            <v-window-item value="publicaciones">
              <div v-if="esAdminDelNegocio" class="d-flex justify-end mb-3">
                <v-btn color="primary" @click="abrirDialogoPublicacion()">
                  <v-icon class="mr-1">mdi-plus</v-icon>
                  Nueva publicación
                </v-btn>
              </div>

              <div v-if="publicaciones.length === 0" class="text-center py-8 text-medium-emphasis">
                Este negocio aún no tiene publicaciones.
              </div>

              <div v-else class="grid-feed">
                <div v-for="pub in publicaciones" :key="pub.idpublicacion" class="grid-item">
                  <div class="grid-img d-flex align-center justify-center">
                    <v-img
                      v-if="pub.contenido && pub.contenido.startsWith('data:image')"
                      :src="pub.contenido"
                      cover
                      width="100%"
                      height="100%"
                    />
                    <v-icon v-else size="40" color="white">mdi-image</v-icon>
                  </div>
                  <div class="grid-overlay d-flex align-center justify-center">
                    <v-icon color="white" class="mr-2">mdi-heart</v-icon>
                    <span class="text-white font-weight-bold">{{ pub.likes }}</span>
                  </div>

                  <div v-if="esAdminDelNegocio" class="admin-actions">
                    <v-btn icon size="small" color="primary" @click.stop="abrirDialogoPublicacion(pub)">
                      <v-icon size="16">mdi-pencil</v-icon>
                    </v-btn>
                    <v-btn icon size="small" color="error" @click.stop="confirmarEliminar('publicacion', pub)">
                      <v-icon size="16">mdi-delete</v-icon>
                    </v-btn>
                  </div>
                </div>
              </div>
            </v-window-item>

            <!-- PRODUCTOS -->
            <v-window-item value="productos">
              <div v-if="esAdminDelNegocio" class="d-flex justify-end mb-3">
                <v-btn color="primary" @click="abrirDialogoProducto()">
                  <v-icon class="mr-1">mdi-plus</v-icon>
                  Nuevo producto
                </v-btn>
              </div>

              <div v-if="productos.length === 0" class="text-center py-8 text-medium-emphasis">
                Este negocio aún no tiene productos.
              </div>

              <div v-else class="grid-productos">
                <v-card
                  v-for="prod in productos"
                  :key="prod.idproducto"
                  class="producto-card"
                  elevation="1"
                >
                  <div class="producto-img d-flex align-center justify-center">
                    <v-img v-if="prod.foto" :src="prod.foto" cover width="100%" height="100%" />
                    <v-icon v-else size="40" color="white">mdi-shopping</v-icon>
                  </div>
                  <v-card-text class="pa-3">
                    <div class="d-flex align-center justify-space-between mb-1">
                      <p class="font-weight-bold mb-0 text-truncate">{{ prod.nombre }}</p>
                      <v-chip
                        :color="prod.estado === 'Disponible' ? 'success' : 'error'"
                        size="x-small"
                        variant="tonal"
                      >
                        {{ prod.estado }}
                      </v-chip>
                    </div>
                    <p class="text-caption text-medium-emphasis mb-2 text-truncate">
                      {{ prod.descripcion }}
                    </p>
                    <p class="text-h6 font-weight-bold mb-2 text-primary">${{ prod.precio }}</p>

                    <div v-if="esAdminDelNegocio" class="d-flex justify-end ga-1">
                      <v-btn icon size="small" variant="text" color="primary" @click="abrirDialogoProducto(prod)">
                        <v-icon size="18">mdi-pencil</v-icon>
                      </v-btn>
                      <v-btn icon size="small" variant="text" color="error" @click="confirmarEliminar('producto', prod)">
                        <v-icon size="18">mdi-delete</v-icon>
                      </v-btn>
                    </div>
                  </v-card-text>
                </v-card>
              </div>
            </v-window-item>

            <!-- SERVICIOS -->
            <v-window-item value="servicios">
              <div v-if="esAdminDelNegocio" class="d-flex justify-end mb-3">
                <v-btn color="deep-purple" @click="abrirDialogoServicio()">
                  <v-icon class="mr-1">mdi-plus</v-icon>
                  Asignar servicio
                </v-btn>
              </div>

              <div v-if="servicios.length === 0" class="text-center py-8 text-medium-emphasis">
                Este negocio no tiene servicios asignados.
              </div>

              <v-card
                v-for="ser in servicios"
                :key="ser.idservicio"
                class="mb-3"
                elevation="1"
              >
                <div class="d-flex align-center pa-3">
                  <v-avatar color="deep-purple" size="40">
                    <v-icon color="white">mdi-tools</v-icon>
                  </v-avatar>
                  <div class="ml-3 flex-grow-1">
                    <p class="font-weight-bold mb-0">{{ ser.nombre }}</p>
                    <p class="text-caption text-medium-emphasis mb-0">
                      {{ ser.descripcion }}
                    </p>
                  </div>

                  <div v-if="esAdminDelNegocio">
                    <v-btn
                      icon
                      size="small"
                      variant="text"
                      color="error"
                      @click="confirmarEliminar('servicio', ser)"
                    >
                      <v-icon size="18">mdi-delete</v-icon>
                    </v-btn>
                  </div>
                </div>
              </v-card>
            </v-window-item>

            <!-- PROMOCIONES -->
            <v-window-item value="promociones">
              <div v-if="esAdminDelNegocio" class="d-flex justify-end mb-3">
                <v-btn color="deep-purple" @click="abrirDialogoPromocion()">
                  <v-icon class="mr-1">mdi-plus</v-icon>
                  Nueva promoción
                </v-btn>
              </div>

              <div v-if="promociones.length === 0" class="text-center py-8 text-medium-emphasis">
                Este negocio no tiene promociones activas.
              </div>

              <v-card v-for="promo in promociones" :key="promo.idpromocion" class="mb-3" elevation="1">
                <div class="d-flex align-center pa-3">
                  <v-avatar color="deep-purple" size="40">
                    <v-icon color="white">mdi-sale</v-icon>
                  </v-avatar>
                  <div class="ml-3 flex-grow-1">
                    <p class="font-weight-bold mb-0">{{ promo.descripcion }}</p>
                    <p class="text-caption text-medium-emphasis mb-0">
                      Del {{ promo.fechainicio }} al {{ promo.fechafin }}
                    </p>
                  </div>

                  <div v-if="esAdminDelNegocio">
                    <v-btn icon size="small" variant="text" color="primary" @click="abrirDialogoPromocion(promo)">
                      <v-icon size="18">mdi-pencil</v-icon>
                    </v-btn>
                    <v-btn icon size="small" variant="text" color="error" @click="confirmarEliminar('promocion', promo)">
                      <v-icon size="18">mdi-delete</v-icon>
                    </v-btn>
                  </div>
                </div>
              </v-card>
            </v-window-item>

            <!-- RESEÑAS -->
            <v-window-item value="resenas">
              <div v-if="!esAdminDelNegocio" class="d-flex justify-end mb-3">
                <v-btn color="primary" @click="abrirDialogoResenna()">
                  <v-icon class="mr-1">mdi-comment-plus</v-icon>
                  Agregar reseña
                </v-btn>
              </div>

              <v-alert v-if="esAdminDelNegocio" type="info" variant="tonal" density="compact" class="mb-3">
                No puedes reseñar tu propio negocio.
              </v-alert>

              <div v-if="resenas.length === 0" class="text-center py-8 text-medium-emphasis">
                Este negocio aún no tiene reseñas. ¡Sé el primero!
              </div>

              <div v-else>
                <v-card v-for="res in resenas" :key="res.id" class="mb-3" elevation="1">
                  <div class="pa-3">
                    <div class="d-flex align-center mb-2">
                      <v-avatar color="primary" size="36">
                        <v-icon color="white" size="20">mdi-account</v-icon>
                      </v-avatar>
                      <div class="ml-3 flex-grow-1">
                        <p class="font-weight-bold mb-0">
                          {{ res.idusuario }}
                          <v-chip
                            v-if="res.idusuario === usuarioLogueado?.nombreusuario"
                            size="x-small"
                            color="primary"
                            variant="tonal"
                            class="ml-2"
                          >
                            Tú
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

                      <div v-if="res.idusuario === usuarioLogueado?.nombreusuario">
                        <v-btn icon size="small" variant="text" color="primary" @click="abrirDialogoResenna(res)">
                          <v-icon size="18">mdi-pencil</v-icon>
                        </v-btn>
                        <v-btn icon size="small" variant="text" color="error" @click="confirmarEliminar('resenna', res)">
                          <v-icon size="18">mdi-delete</v-icon>
                        </v-btn>
                      </div>
                    </div>
                    <p class="text-body-2 mb-0">{{ res.opinion }}</p>
                  </div>
                </v-card>
              </div>
            </v-window-item>

          </v-window>
        </v-card>
      </v-col>
    </v-row>

    <!-- DIÁLOGO: Publicación -->
    <v-dialog v-model="dialogPublicacion" max-width="500">
      <v-card class="crearPublicacion">
        <v-card-title>
          {{ editandoPublicacion ? 'Editar publicación' : 'Nueva publicación' }}
        </v-card-title>
        <v-card-text>
          <v-textarea
            v-model="formPublicacion.descripcion"
            label="Descripción"
            variant="outlined"
            rows="2"
            class="mb-4"
          />

          <div class="logo-upload mt-2">
            <p class="font-weight-bold mb-2">Imagen de la publicación</p>

            <div class="d-flex align-center">
              <v-avatar size="80" rounded class="logo-preview mr-4">
                <v-img
                  v-if="formPublicacion.contenido && formPublicacion.contenido.startsWith('data:image')"
                  :src="formPublicacion.contenido"
                  cover
                />
                <v-icon v-else size="40" color="white">mdi-image</v-icon>
              </v-avatar>

              <div>
                <v-btn color="primary" variant="tonal" size="small" @click="seleccionarArchivoPublicacion">
                  <v-icon class="mr-1">mdi-upload</v-icon>
                  Subir imagen
                </v-btn>

                <v-btn
                  v-if="formPublicacion.contenido && formPublicacion.contenido.startsWith('data:image')"
                  color="error"
                  variant="text"
                  size="small"
                  class="ml-2"
                  @click="formPublicacion.contenido = ''"
                >
                  Quitar
                </v-btn>

                <input
                  ref="fileInputPublicacion"
                  type="file"
                  accept="image/*"
                  style="display: none;"
                  @change="onFileChangePublicacion"
                />

                <p class="text-caption text-medium-emphasis mt-2 mb-0">
                  Máx. 500KB · JPG, PNG
                </p>
              </div>
            </div>
          </div>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogPublicacion = false">Cancelar</v-btn>
          <v-btn color="primary" @click="guardarPublicacion">Guardar</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- DIÁLOGO: Producto -->
    <v-dialog v-model="dialogProducto" max-width="500">
      <v-card class="crearProducto">
        <v-card-title>
          {{ editandoProducto ? 'Editar producto' : 'Nuevo producto' }}
        </v-card-title>
        <v-card-text>
          <v-text-field v-model="formProducto.nombre" label="Nombre" variant="outlined" class="mb-2" />
          <v-textarea v-model="formProducto.descripcion" label="Descripción" variant="outlined" rows="2" class="mb-2" />
          <v-text-field v-model.number="formProducto.precio" label="Precio" type="number" variant="outlined" class="mb-2" />

          <div class="logo-upload mt-4">
            <p class="font-weight-bold mb-2">Foto del producto</p>

            <div class="d-flex align-center">
              <v-avatar size="80" rounded class="logo-preview mr-4">
                <v-img v-if="formProducto.foto" :src="formProducto.foto" cover />
                <v-icon v-else size="40" color="white">mdi-shopping</v-icon>
              </v-avatar>

              <div>
                <v-btn color="primary" variant="tonal" size="small" @click="seleccionarArchivoProducto">
                  <v-icon class="mr-1">mdi-upload</v-icon>
                  Subir imagen
                </v-btn>

                <v-btn
                  v-if="formProducto.foto"
                  color="error"
                  variant="text"
                  size="small"
                  class="ml-2"
                  @click="formProducto.foto = ''"
                >
                  Quitar
                </v-btn>

                <input
                  ref="fileInputProducto"
                  type="file"
                  accept="image/*"
                  style="display: none;"
                  @change="onFileChangeProducto"
                />

                <p class="text-caption text-medium-emphasis mt-2 mb-0">
                  Máx. 500KB · JPG, PNG
                </p>
              </div>
            </div>
          </div>

          <v-select
            v-model="formProducto.estado"
            :items="['Disponible', 'Agotado', 'Descontinuado']"
            label="Estado"
            variant="outlined"
            class="mt-4"
          />
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogProducto = false">Cancelar</v-btn>
          <v-btn color="primary" @click="guardarProducto">Guardar</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- DIÁLOGO: Servicio -->
    <v-dialog v-model="dialogServicio" max-width="500">
      <v-card class="crearServicio">
        <v-card-title>Asignar servicio</v-card-title>
        <v-card-text>
          <p class="text-caption text-medium-emphasis mb-3">
            Servicios disponibles para este tipo de negocio ({{ negocio.tipoNombre }}).
          </p>

          <v-select
            v-if="serviciosFiltradosPorTipo.length > 0"
            v-model="formServicio.idservicio"
            :items="serviciosFiltradosPorTipo"
            item-title="nombre"
            item-value="idservicio"
            label="Servicio"
            prepend-inner-icon="mdi-tools"
            variant="outlined"
            class="mb-2"
          />

          <v-alert
            v-else
            type="info"
            variant="tonal"
            density="compact"
          >
            No hay servicios disponibles para este tipo de negocio.
          </v-alert>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogServicio = false">Cancelar</v-btn>
          <v-btn
            color="deep-purple"
            :disabled="serviciosFiltradosPorTipo.length === 0"
            @click="guardarServicio"
          >
            Asignar
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- DIÁLOGO: Promoción -->
    <v-dialog v-model="dialogPromocion" max-width="500">
      <v-card class="crearPromocion">
        <v-card-title>
          {{ editandoPromocion ? 'Editar promoción' : 'Nueva promoción' }}
        </v-card-title>
        <v-card-text>
          <v-textarea
            v-model="formPromocion.descripcion"
            label="Descripción"
            variant="outlined"
            rows="2"
            class="mb-2"
          />

          <!-- Fecha inicio -->
          <v-menu v-model="menuInicio" :close-on-content-click="false" offset-y>
            <template v-slot:activator="{ props }">
              <v-text-field
                v-model="formPromocion.fechainicio"
                label="Fecha inicio"
                variant="outlined"
                readonly
                prepend-inner-icon="mdi-calendar"
                v-bind="props"
                class="mb-2"
                :error-messages="erroresPromocion.fechainicio"
              />
            </template>
            <v-date-picker
              v-model="formPromocion.fechainicio"
              :min="hoy"
              @update:model-value="menuInicio = false; validarFechaInicio()"
            />
          </v-menu>

          <!-- Fecha fin -->
          <v-menu v-model="menuFin" :close-on-content-click="false" offset-y>
            <template v-slot:activator="{ props }">
              <v-text-field
                v-model="formPromocion.fechafin"
                label="Fecha fin"
                variant="outlined"
                readonly
                prepend-inner-icon="mdi-calendar"
                v-bind="props"
                :error-messages="erroresPromocion.fechafin"
              />
            </template>
            <v-date-picker
              v-model="formPromocion.fechafin"
              :min="formPromocion.fechainicio || hoy"
              @update:model-value="menuFin = false; validarFechaFin()"
            />
          </v-menu>
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogPromocion = false">Cancelar</v-btn>
          <v-btn color="deep-purple" @click="guardarPromocion">Guardar</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- DIÁLOGO: Reseña -->
    <v-dialog v-model="dialogResenna" max-width="500">
      <v-card class="crearResena">
        <v-card-title>
          {{ editandoResenna ? 'Editar reseña' : 'Nueva reseña' }}
        </v-card-title>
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

    <!-- DIÁLOGO: Confirmar eliminación -->
    <v-dialog v-model="dialogEliminar" max-width="400">
      <v-card class="eliminación">
        <v-card-title>Confirmar eliminación</v-card-title>
        <v-card-text>
          ¿Seguro que quieres eliminar
          <strong>{{ elementoAEliminar?.descripcion || elementoAEliminar?.opinion || elementoAEliminar?.nombre }}</strong>?
        </v-card-text>
        <v-card-actions>
          <v-spacer />
          <v-btn variant="text" @click="dialogEliminar = false">Cancelar</v-btn>
          <v-btn color="error" @click="eliminarConfirmado">Eliminar</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

        <!-- DIÁLOGO: Mensajes (éxito / error) -->
    <v-dialog v-model="dialogMensaje" max-width="420">
      <v-card :class="tipoMensaje === 'error' ? 'dialog-error' : 'dialog-exito'">
        <v-card-title class="d-flex align-center">
          <v-icon :color="tipoMensaje === 'error' ? 'error' : 'success'" class="mr-2">
            {{ tipoMensaje === 'error' ? 'mdi-alert-circle' : 'mdi-check-circle' }}
          </v-icon>
          {{ tipoMensaje === 'error' ? 'Error' : 'Éxito' }}
        </v-card-title>
        <v-card-text class="text-body-1">{{ mensaje }}</v-card-text>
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
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import apiClient from '@/api'

const router = useRouter()
const route = useRoute()

const tabActiva = ref<string>('publicaciones')

const fileInputProducto = ref<any>(null)
const fileInputPublicacion = ref<any>(null)

const usuarioLogueado = ref<any>(null)
const negocio = ref<any>({
  idnegocio: '', nombre: '', descripcion: '', cuentaadmin: '',
  tipo: '', tipoNombre: '', ubicacion: '', logo: null
})
const publicaciones = ref<any[]>([])
const productos = ref<any[]>([])
const servicios = ref<any[]>([])
const serviciosDisponibles = ref<any[]>([])
const promociones = ref<any[]>([])
const resenas = ref<any[]>([])

const cargando = ref<boolean>(false)
const error = ref<string>('')

// ============ RELACIÓN TIPO DE NEGOCIO → SERVICIOS PERMITIDOS ============
// Ajusta los IDs según tu tabla `servicio`.
// Ejecuta en pgAdmin: SELECT id, nombre FROM servicio;
const serviciosPorTipo: Record<string, string[]> = {
  'Restaurant':           ['S007','S003', 'S004', 'S005'],
  'Comida China':         ['S007','S003', 'S004', 'S005'],
  'Comida Italiana':      ['S007','S003', 'S004', 'S005'],
  'Comida Japonesa':      ['S007','S003', 'S004', 'S005'],
  'Cafetería':            ['S007','S003'],
  'Decoracion':           ['S007','S005'],
  'Educacion':            ['S007','S006'],
  'Entretenimiento':      ['S005', 'S003'],
  'Joyeria':              ['S007','S008'],
  'Limpieza':             ['S003'],
  'Tienda Ropa':          ['S007', 'S005','S008'],
  'Venta alimentos':      ['S007', 'S003']
}

// ============ SUBIDA DE IMÁGENES ============
function seleccionarArchivoProducto() {
  fileInputProducto.value?.click()
}

function onFileChangeProducto(event: any) {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 500 * 1024) { alert('Máximo 500KB.'); return }
  if (!file.type.startsWith('image/')) { alert('Debe ser imagen.'); return }

  const reader = new FileReader()
  reader.onload = (e: any) => { formProducto.value.foto = e.target.result }
  reader.readAsDataURL(file)
}

function seleccionarArchivoPublicacion() {
  fileInputPublicacion.value?.click()
}

function onFileChangePublicacion(event: any) {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 500 * 1024) { alert('Máximo 500KB.'); return }
  if (!file.type.startsWith('image/')) { alert('Debe ser imagen.'); return }

  const reader = new FileReader()
  reader.onload = (e: any) => { formPublicacion.value.contenido = e.target.result }
  reader.readAsDataURL(file)
}

// ============ PERMISOS ============
const esAdminDelNegocio = computed(() => {
  if (!usuarioLogueado.value || !negocio.value.cuentaadmin) return false
  return usuarioLogueado.value.nombreusuario === negocio.value.cuentaadmin
})

const miResenna = computed(() => {
  if (!usuarioLogueado.value) return null
  return resenas.value.find(r => r.idusuario === usuarioLogueado.value.nombreusuario) || null
})

// ============ SERVICIOS FILTRADOS POR TIPO ============
const serviciosFiltradosPorTipo = computed(() => {
  // Si no hay tipo de negocio, devolver todos
  if (!negocio.value.tipo) return serviciosDisponibles.value

  const permitidos = serviciosPorTipo[negocio.value.tipo]
  if (!permitidos) return serviciosDisponibles.value  // Si no hay mapeo para el tipo, mostrar todos

  // También filtrar los que YA están asignados al negocio
  const yaAsignados = servicios.value.map(s => s.idservicio)
  return serviciosDisponibles.value.filter(
    s => permitidos.includes(s.idservicio) && !yaAsignados.includes(s.idservicio)
  )
})

// ============ COMPUTED ============
const promedioEstrellas = computed(() => {
  if (resenas.value.length === 0) return 0
  const suma = resenas.value.reduce((acc, r) => acc + r.cantidadestrellas, 0)
  return suma / resenas.value.length
})

const totalResenas = computed(() => resenas.value.length)

// ============ FECHA DE HOY (computed para que siempre esté al día) ============
const hoy = computed(() => new Date().toISOString().slice(0, 10))

// ============ CARGA ============
async function cargarTodo() {
  const id = route.params.id as string
  if (!id) { error.value = 'ID no especificado'; return }

  cargando.value = true
  error.value = ''

  try {
    const [negRes, pubRes, prodRes, promRes, resRes] = await Promise.all([
      apiClient.get(`/negocios/${id}`),
      apiClient.get(`/publicaciones/negocio/${id}`),
      apiClient.get(`/productos/negocio/${id}`),
      apiClient.get(`/promociones/negocio/${id}`),
      apiClient.get(`/resennas/negocio/${id}`)
    ])
    negocio.value = negRes.data
    publicaciones.value = pubRes.data
    productos.value = prodRes.data
    promociones.value = promRes.data
    resenas.value = resRes.data
  } catch (e: any) {
    console.error(e)
    error.value = e.response?.status === 404 ? 'Negocio no encontrado' : 'Error al cargar'
    cargando.value = false
    return
  }

  // Servicios por separado (tolerante a fallos)
  try {
    const { data } = await apiClient.get(`/servicios/negocio/${id}`)
    servicios.value = data
  } catch (e) {
    console.warn('Endpoint /servicios/negocio no disponible')
    servicios.value = []
  }

  // Servicios disponibles del sistema (tolerante a fallos)
  try {
    const { data } = await apiClient.get('/servicios')
    serviciosDisponibles.value = data
  } catch (e) {
    console.warn('Endpoint /servicios no disponible')
    serviciosDisponibles.value = []
  }

  cargando.value = false
}

async function recargarPublicaciones() {
  const id = route.params.id as string
  try {
    const { data } = await apiClient.get(`/publicaciones/negocio/${id}`)
    publicaciones.value = data
  } catch (e) { console.error(e) }
}

async function recargarProductos() {
  const id = route.params.id as string
  try {
    const { data } = await apiClient.get(`/productos/negocio/${id}`)
    productos.value = data
  } catch (e) { console.error(e) }
}

async function recargarServicios() {
  const id = route.params.id as string
  try {
    const { data } = await apiClient.get(`/servicios/negocio/${id}`)
    servicios.value = data
  } catch (e) { console.error(e) }
}

async function recargarPromociones() {
  const id = route.params.id as string
  try {
    const { data } = await apiClient.get(`/promociones/negocio/${id}`)
    promociones.value = data
  } catch (e) { console.error(e) }
}

async function recargarResenas() {
  const id = route.params.id as string
  try {
    const { data } = await apiClient.get(`/resennas/negocio/${id}`)
    resenas.value = data
  } catch (e) { console.error(e) }
}

function cargarUsuario() {
  const stored = localStorage.getItem('usuario')
  if (stored) usuarioLogueado.value = JSON.parse(stored)
}

onMounted(() => {
  cargarUsuario()
  cargarTodo()
})

watch(() => route.params.id, cargarTodo)

// ============ DIÁLOGOS ============
const dialogPublicacion = ref(false)
const dialogProducto = ref(false)
const dialogServicio = ref(false)
const dialogPromocion = ref(false)
const dialogResenna = ref(false)
const dialogEliminar = ref(false)

const editandoPublicacion = ref(false)
const editandoProducto = ref(false)
const editandoPromocion = ref(false)
const editandoResenna = ref(false)
const menuInicio = ref(false)
const menuFin = ref(false)

const formPublicacion = ref<any>({ idpublicacion: '', descripcion: '', contenido: '' })
const formProducto = ref<any>({ idproducto: '', nombre: '', descripcion: '', precio: 0, foto: '', estado: 'Disponible' })
const formServicio = ref<any>({ idservicio: '', idnegocio: '' })
const formPromocion = ref<any>({ idpromocion: '', descripcion: '', fechainicio: '', fechafin: '' })
const formResenna = ref<any>({ id: '', opinion: '', cantidadestrellas: 5 })

const elementoAEliminar = ref<any>(null)
const tipoAEliminar = ref<string>('')

// ============ VALIDACIÓN DE PROMOCIONES ============
const erroresPromocion = ref<{ fechainicio: string; fechafin: string }>({
  fechainicio: '',
  fechafin: ''
})

function validarFechaInicio(): boolean {
  erroresPromocion.value.fechainicio = ''
  const v = formPromocion.value.fechainicio
  if (!v) {
    erroresPromocion.value.fechainicio = 'La fecha de inicio es obligatoria.'
    return false
  }
  if (v < hoy.value) {
    erroresPromocion.value.fechainicio = 'La fecha de inicio no puede ser anterior a hoy.'
    return false
  }
  // Si la fecha fin ya existe y quedó menor que la nueva inicio, avisa
  if (formPromocion.value.fechafin && formPromocion.value.fechafin < v) {
    erroresPromocion.value.fechafin = 'La fecha de fin debe ser igual o posterior a la de inicio.'
  } else {
    erroresPromocion.value.fechafin = ''
  }
  return true
}

function validarFechaFin(): boolean {
  erroresPromocion.value.fechafin = ''
  const v = formPromocion.value.fechafin
  if (!v) {
    erroresPromocion.value.fechafin = 'La fecha de fin es obligatoria.'
    return false
  }
  if (v < hoy.value) {
    erroresPromocion.value.fechafin = 'La fecha de fin no puede ser anterior a hoy.'
    return false
  }
  if (formPromocion.value.fechainicio && v < formPromocion.value.fechainicio) {
    erroresPromocion.value.fechafin = 'La fecha de fin debe ser igual o posterior a la de inicio.'
    return false
  }
  return true
}

function validarPromocion(): boolean {
  const okInicio = validarFechaInicio()
  const okFin = validarFechaFin()
  return okInicio && okFin
}

// ============ PUBLICACIONES ============
function abrirDialogoPublicacion(pub?: any) {
  if (pub) {
    editandoPublicacion.value = true
    formPublicacion.value = { ...pub }
  } else {
    editandoPublicacion.value = false
    formPublicacion.value = { idpublicacion: '', descripcion: '', contenido: '' }
  }
  dialogPublicacion.value = true
}

async function guardarPublicacion() {
  try {
    const payload = {
      idnegocio: negocio.value.idnegocio,
      contenido: formPublicacion.value.contenido || '',
      descripcion: formPublicacion.value.descripcion,
      fechapublicacion: new Date().toISOString().slice(0, 10)
    }

    if (editandoPublicacion.value) {
      await apiClient.put(`/publicaciones/${formPublicacion.value.idpublicacion}`, payload)
    } else {
      await apiClient.post('/publicaciones', payload)
    }

    dialogPublicacion.value = false
    await recargarPublicaciones()
  } catch (e: any) {
    console.error(e)
    alert('Error: ' + (e.response?.data?.mensaje || e.message))
  }
}

// ============ PRODUCTOS ============
function abrirDialogoProducto(prod?: any) {
  if (prod) {
    editandoProducto.value = true
    formProducto.value = { ...prod }
  } else {
    editandoProducto.value = false
    formProducto.value = { idproducto: '', nombre: '', descripcion: '', precio: 0, foto: '', estado: 'Disponible' }
  }
  dialogProducto.value = true
}

async function guardarProducto() {
  // Validación cliente
  if (!formProducto.value.nombre?.trim()) {
    mostrarMensaje('El nombre del producto es obligatorio.', 'error')
    return
  }
  if (!formProducto.value.descripcion?.trim()) {
    mostrarMensaje('La descripción del producto es obligatoria.', 'error')
    return
  }
  const precio = Number(formProducto.value.precio)
  if (!Number.isFinite(precio) || precio <= 0) {
    mostrarMensaje('El precio debe ser un número mayor que 0.', 'error')
    return
  }

  try {
    const payload = {
      nombre: formProducto.value.nombre,
      idnegocio: negocio.value.idnegocio,
      foto: formProducto.value.foto || '',
      descripcion: formProducto.value.descripcion,
      precio: precio,
      estado: formProducto.value.estado
    }

    if (editandoProducto.value) {
      await apiClient.put(`/productos/${formProducto.value.idproducto}`, {
        ...payload,
        idproducto: formProducto.value.idproducto
      })
    } else {
      await apiClient.post('/productos', payload)
    }

    dialogProducto.value = false
    mostrarMensaje(
      editandoProducto.value ? 'Producto actualizado.' : 'Producto creado.',
      'exito'
    )
    await recargarProductos()
  } catch (err: any) {
    console.error('Error al guardar producto:', err)
    mostrarMensaje(err.message || 'No se pudo guardar el producto.', 'error')
  }
}

// ============ SERVICIOS ============
function abrirDialogoServicio() {
  formServicio.value = {
    idservicio: '',
    idnegocio: negocio.value.idnegocio
  }
  dialogServicio.value = true
}

async function guardarServicio() {
  if (!formServicio.value.idservicio) {
    mostrarMensaje('Debes elegir un servicio.', 'error')
    return
  }

  const permitidos = serviciosPorTipo[negocio.value.tipo] || []
  if (permitidos.length > 0 && !permitidos.includes(formServicio.value.idservicio)) {
    mostrarMensaje('Este servicio no está disponible para este tipo de negocio.', 'error')
    return
  }

  try {
    await apiClient.post('/servicios/negocio', {
      idservicio: formServicio.value.idservicio,
      idnegocio: negocio.value.idnegocio
    })
    dialogServicio.value = false
    mostrarMensaje('Servicio asignado correctamente.', 'exito')
    await recargarServicios()
  } catch (err: any) {
    console.error('Error al asignar servicio:', err)
    mostrarMensaje(err.message || 'No se pudo asignar el servicio.', 'error')
  }
}

// ============ PROMOCIONES ============
function abrirDialogoPromocion(promo?: any) {
  menuInicio.value = false
  menuFin.value = false
  erroresPromocion.value = { fechainicio: '', fechafin: '' }
  if (promo) {
    editandoPromocion.value = true
    formPromocion.value = { ...promo }
  } else {
    editandoPromocion.value = false
    formPromocion.value = { idpromocion: '', descripcion: '', fechainicio: '', fechafin: '' }
  }
  dialogPromocion.value = true
}

async function guardarPromocion() {
  if (!validarPromocion()) return

  try {
    const payload = {
      idnegocio: negocio.value.idnegocio,
      descripcion: formPromocion.value.descripcion,
      fechainicio: formPromocion.value.fechainicio,
      fechafin: formPromocion.value.fechafin
    }

    if (editandoPromocion.value) {
      await apiClient.put(`/promociones/${formPromocion.value.idpromocion}`, {
        ...payload, idpromocion: formPromocion.value.idpromocion
      })
    } else {
      await apiClient.post('/promociones', payload)
    }

    dialogPromocion.value = false
    await recargarPromociones()
  } catch (e: any) {
    console.error(e)
    alert('Error: ' + (e.response?.data?.mensaje || e.message))
  }
}

// ============ RESEÑAS ============
function abrirDialogoResenna(res?: any) {
  if (res) {
    editandoResenna.value = true
    formResenna.value = { id: res.id, opinion: res.opinion, cantidadestrellas: res.cantidadestrellas }
  } else {
    editandoResenna.value = false
    formResenna.value = { id: '', opinion: '', cantidadestrellas: 5 }
  }
  dialogResenna.value = true
}

async function guardarResenna() {
  if (!usuarioLogueado.value) return
  try {
    if (editandoResenna.value) {
      await apiClient.put(`/resennas/${formResenna.value.id}`, {
        opinion: formResenna.value.opinion,
        cantidadestrellas: formResenna.value.cantidadestrellas
      })
    } else {
      await apiClient.post('/resennas', {
        idnegocio: negocio.value.idnegocio,
        idusuario: usuarioLogueado.value.nombreusuario,
        opinion: formResenna.value.opinion,
        cantidadestrellas: formResenna.value.cantidadestrellas
      })
    }
    dialogResenna.value = false
    await recargarResenas()
  } catch (e: any) {
    console.error(e)
    alert('Error: ' + (e.response?.data?.mensaje || e.message))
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
    if (tipoAEliminar.value === 'resenna') {
      await apiClient.delete(`/resennas/${elementoAEliminar.value.id}`)
      await recargarResenas()
    } else if (tipoAEliminar.value === 'producto') {
      await apiClient.delete(`/productos/${elementoAEliminar.value.idproducto}`)
      await recargarProductos()
    } else if (tipoAEliminar.value === 'publicacion') {
      await apiClient.delete(`/publicaciones/${elementoAEliminar.value.idpublicacion}`)
      await recargarPublicaciones()
    } else if (tipoAEliminar.value === 'promocion') {
      await apiClient.delete(`/promociones/${elementoAEliminar.value.idpromocion}`)
      await recargarPromociones()
    } else if (tipoAEliminar.value === 'servicio') {
      await apiClient.delete(`/servicios/negocio/${negocio.value.idnegocio}/${elementoAEliminar.value.idservicio}`)
      await recargarServicios()
    }
  } catch (e: any) {
    console.error(e)
    alert('Error al eliminar: ' + (e.response?.data?.mensaje || e.message))
  }

  dialogEliminar.value = false
  elementoAEliminar.value = null
}

// ============ DIÁLOGO DE MENSAJES ============
const dialogMensaje = ref(false)
const mensaje = ref('')
const tipoMensaje = ref<'error' | 'exito'>('error')

function mostrarMensaje(texto: string, tipo: 'error' | 'exito' = 'error') {
  mensaje.value = texto
  tipoMensaje.value = tipo
  dialogMensaje.value = true
}

</script>

<style scoped>
.btnAtras { background-color: #4C1D95; color: #FFFFFF; }
.tarjeta { background-color: #FFFFFF; width: 100%; border-radius: 12px; }
.logo-negocio { background: linear-gradient(135deg, #667eea, #764ba2); flex-shrink: 0; overflow: hidden; }

.grid-feed { display: grid; grid-template-columns: repeat(3, 1fr); gap: 4px; }
.grid-item { position: relative; aspect-ratio: 1 / 1; overflow: hidden; cursor: pointer; border-radius: 4px; }
.grid-img { width: 100%; height: 100%; background: linear-gradient(135deg, #f093fb, #f5576c); overflow: hidden; }
.grid-overlay { position: absolute; inset: 0; background: rgba(0, 0, 0, 0.4); opacity: 0; transition: opacity 0.2s; }
.grid-item:hover .grid-overlay { opacity: 1; }

.admin-actions { position: absolute; top: 4px; right: 4px; display: flex; gap: 4px; opacity: 0; transition: opacity 0.2s; }
.grid-item:hover .admin-actions { opacity: 1; }

.grid-productos { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.producto-card { border-radius: 10px; overflow: hidden; transition: transform 0.2s; }
.producto-card:hover { transform: translateY(-3px); }
.producto-img { height: 100px; background: linear-gradient(135deg, #10b981, #059669); overflow: hidden; }

.logo-preview { background: linear-gradient(135deg, #667eea, #764ba2); overflow: hidden; border: 2px solid #ddd; flex-shrink: 0; }
.logo-upload { border: 2px dashed #ddd; border-radius: 12px; padding: 16px; background: #fafafa; }

.eliminación { background-color: #EDE9FE; }
.crearPublicacion { background-color: #EDE9FE; }
.crearProducto { background-color: #EDE9FE; }
.crearPromocion { background-color: #EDE9FE; }
.crearResena { background-color: #EDE9FE; }
</style>