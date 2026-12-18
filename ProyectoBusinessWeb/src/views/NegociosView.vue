<template>
  <v-container class="negocios-container" fluid>

    <!-- Botón Atrás -->
    <v-btn
      class="btnAtras"
      icon
      style="position: absolute; top: 16px; left: 26px; z-index: 1;"
      @click="router.push('/')"
      variant="text"
    >
      <v-icon>mdi-arrow-left</v-icon>
    </v-btn>

    <!-- Barra de búsqueda -->
    <v-row justify="center" class="mt-4">
      <v-col cols="12" md="8" lg="6">
        <v-text-field
          v-model="busqueda"
          placeholder="Buscar negocios"
          prepend-inner-icon="mdi-magnify"
          variant="solo"
          rounded
          density="comfortable"
          hide-details
          clearable
        />
      </v-col>
    </v-row>

    <!-- Grid de negocios -->
    <v-row justify="center" class="mt-6">
      <v-col cols="12" md="10" lg="8">
        <div class="d-flex align-center mb-4">
          <v-icon color="primary" class="mr-2">mdi-store</v-icon>
          <h2 class="text-h6 font-weight-bold">Negocios</h2>
        </div>

        <!-- Cargando -->
        <div v-if="cargando" class="text-center py-8">
          <v-progress-circular indeterminate color="primary" />
          <p class="mt-2 text-medium-emphasis">Cargando negocios...</p>
        </div>

        <!-- Error -->
        <v-alert
          v-else-if="error"
          type="error"
          variant="tonal"
          class="mb-4"
        >
          {{ error }}
        </v-alert>

        <!-- Sin resultados -->
        <div
          v-else-if="negociosFiltrados.length === 0"
          class="text-center py-8 text-medium-emphasis"
        >
          No se encontraron negocios.
        </div>

        <!-- Grid -->
        <div v-else class="negocios-grid">
          <v-card
            v-for="neg in negociosFiltrados"
            :key="neg.idnegocio"
            class="negocio-card"
            elevation="2"
            @click="irAlNegocio(neg.idnegocio)"
          >
            <!-- Logo -->
            <div class="negocio-logo d-flex align-center justify-center">
              <v-img
                v-if="neg.logo"
                :src="neg.logo"
                cover
                width="100%"
                height="100%"
              />
              <v-icon v-else size="60" color="white">mdi-store</v-icon>
            </div>

            <!-- Info -->
            <v-card-text class="pa-3">
              <p class="font-weight-bold text-body-1 mb-1 text-truncate">
                {{ neg.nombre }}
              </p>
              <p class="text-caption text-medium-emphasis mb-2 text-truncate">
                {{ neg.descripcion }}
              </p>
              <v-chip size="x-small" color="primary" variant="tonal">
                {{ neg.tipoNombre }}
              </v-chip>
            </v-card-text>
          </v-card>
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
const negocios = ref<any[]>([])
const cargando = ref(false)
const error = ref('')

// Cargar todos los negocios del backend
async function cargarNegocios() {
  cargando.value = true
  error.value = ''
  try {
    const { data } = await apiClient.get('/negocios')
    negocios.value = data
  } catch (e) {
    error.value = 'Error al cargar negocios'
    console.error(e)
  } finally {
    cargando.value = false
  }
}

onMounted(cargarNegocios)

// Filtro por búsqueda local (sobre los ya cargados)
const negociosFiltrados = computed(() => {
  if (!busqueda.value) return negocios.value
  const q = busqueda.value.toLowerCase()
  return negocios.value.filter(n =>
    n.nombre?.toLowerCase().includes(q) ||
    n.descripcion?.toLowerCase().includes(q) ||
    n.tipoNombre?.toLowerCase().includes(q)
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


.negocios-container {
  padding-bottom: 80px; /* espacio para la barra inferior */
}

/* Grid de 2 columnas */
.negocios-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

/* Responsive: en móviles, 1 columna */
@media (max-width: 600px) {
  .negocios-grid {
    grid-template-columns: 1fr;
  }
}

.negocio-card {
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.negocio-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15) !important;
}

/* Logo (imagen placeholder) */
.negocio-logo {
  height: 140px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  overflow: hidden;
}
</style>