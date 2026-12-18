<template>
  <v-container class="promociones-container" fluid>

     <v-btn
      class="btnAtras"
      icon
      style="position: absolute; top: 16px; left: 26px; z-index: 1;"
      @click="router.push('/login')" ;
      variant="text"
    >
      <v-icon>mdi-arrow-left</v-icon>
    </v-btn>

    <!-- Barra de búsqueda -->
    <v-row justify="center" class="mt-4">
      <v-col cols="12" md="8" lg="6">
        <v-text-field
          v-model="busqueda"
          placeholder="Buscar promociones"
          prepend-inner-icon="mdi-magnify"
          variant="solo"
          rounded
          density="comfortable"
          hide-details
          clearable
        />
      </v-col>
    </v-row>

    <!-- Grid de promociones -->
    <v-row justify="center" class="mt-6">
      <v-col cols="12" md="10" lg="8">
        <div class="d-flex align-center mb-4">
          <v-icon color="deep-purple" class="mr-2">mdi-sale</v-icon>
          <h2 class="text-h6 font-weight-bold">Promociones</h2>
        </div>

        <div v-if="cargando" class="text-center py-8">
  <v-progress-circular indeterminate color="primary" />
  <p class="mt-2 text-medium-emphasis">Cargando promociones...</p>
</div>

<v-alert v-else-if="error" type="error" variant="tonal" class="mb-4">
  {{ error }}
</v-alert>

<div v-else-if="promocionesFiltradas.length === 0" class="text-center py-8 text-medium-emphasis">
  No se encontraron promociones.
</div>

<div v-else class="promociones-grid">
  <!-- tus tarjetas -->
</div>

        <div class="promociones-grid">
          <v-card
          v-for="promo in promocionesFiltradas"
          :key="promo.idpromocion"
          class="promocion-card"
          elevation="2"
          @click="irAlNegocio(promo.idnegocio)"
          >
            <div class="promocion-img d-flex align-center justify-center">
              <v-icon size="60" color="white">mdi-sale</v-icon>
           </div>

           <v-card-text class="pa-3">
             <p class="font-weight-bold text-body-1 mb-1 text-truncate">
               {{ promo.descripcion }}
             </p>
             <p class="text-caption text-medium-emphasis mb-2 text-truncate">
               {{ promo.nombreNegocio }}
              </p>

              <div class="d-flex align-center justify-space-between">
               <v-chip color="deep-purple" size="small" variant="tonal">
                 <v-icon start size="14">mdi-clock-outline</v-icon>
                 Vence: {{ promo.fechafin }}
               </v-chip>
              </div>
           </v-card-text>
          </v-card>
        </div>

        <!-- Mensaje si no hay resultados -->
        <div
          v-if="promocionesFiltradas.length === 0"
          class="text-center py-8 text-medium-emphasis"
        >
          No se encontraron promociones.
        </div>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '@/api'

const router = useRouter()
const busqueda = ref('')
const promociones = ref<any[]>([])
const cargando = ref(false)
const error = ref('')

async function cargarPromociones() {
  cargando.value = true
  error.value = ''
  try {
    const { data } = await apiClient.get('/promociones')
    promociones.value = data
  } catch (e) {
    error.value = 'Error al cargar promociones'
    console.error(e)
  } finally {
    cargando.value = false
  }
}

onMounted(cargarPromociones)

const promocionesFiltradas = computed(() => {
  if (!busqueda.value) return promociones.value
  const q = busqueda.value.toLowerCase()
  return promociones.value.filter(p =>
    p.descripcion?.toLowerCase().includes(q) ||
    p.nombreNegocio?.toLowerCase().includes(q)
  )
})

function irAlNegocio(idnegocio: string) {
  router.push(`/negocio/${idnegocio}`)
}
</script>

<style scoped>
.btnAtras {
  background-color: #4C1D95;
  color: #FFFFFF;
}

.promociones-container {
  padding-bottom: 80px; /* espacio para la barra inferior */
}

/* Grid de 2 columnas */
.promociones-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

/* Responsive: en móviles, 1 columna */
@media (max-width: 600px) {
  .promociones-grid {
    grid-template-columns: 1fr;
  }
}

.promocion-card {
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.promocion-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15) !important;
}

/* Imagen/Logo promocional */
.promocion-img {
  height: 140px;
  background: linear-gradient(135deg, #764ba2, #4C1D95);
}
</style>