<template>
  <v-container class="cont-card fill-height position-relative" fluid>

    <!-- Botón Atrás en la esquina superior izquierda -->
    <v-btn
      class="btnAtras"
      icon
      style="position: absolute; top: 16px; left: 26px; z-index: 1;"
      @click="router.push('/login')"
    >
      <v-icon>mdi-arrow-left</v-icon>
    </v-btn>

    <v-row align="center" justify="center" class="fill-height">
      <v-col cols="12" sm="5" md="4" lg="3">
        <v-card class="login-card pa-4 d-flex flex-column justify-center" elevation="8">

          <v-card-title class="text-center text-h5 font-weight-bold mb-2 mt-4">
            Registro
          </v-card-title>

          <v-card-text>
            <v-form @submit.prevent="hacerRegistro" ref="formRef" class="mt-2 mb-2">

              <v-text-field
                v-model="usuario"
                label="Usuario"
                prepend-inner-icon="mdi-account"
                variant="outlined"
                class="mt-2 mb-2"
                :rules="[v => !!v || 'El usuario es obligatorio']"
                required
              />

              <v-text-field
  v-model="correo"
  label="Correo"
  prepend-inner-icon="mdi-email"
  type="email"
  variant="outlined"
  class="mt-2 mb-2"
  :rules="[
    v => !!v || 'El correo es obligatorio',
    v => /.+@.+\..+/.test(v) || 'El correo no es válido'
  ]"
  required
/>

              <v-text-field
                v-model="contrasenna"
                label="Contraseña"
                prepend-inner-icon="mdi-lock"
                :type="mostrarPass ? 'text' : 'password'"
                :append-inner-icon="mostrarPass ? 'mdi-eye-off' : 'mdi-eye'"
                @click:append-inner="mostrarPass = !mostrarPass"
                variant="outlined"
                class="mt-2 mb-2"
                :rules="[v => !!v || 'La contraseña es obligatoria']"
                required
              />

              <!-- Tipo de cuenta -->
              <div class="mt-4">
  <p class="text-center font-weight-bold mb-2">Elija su tipo de cuenta</p>

  <v-btn-toggle
    v-model="tipousuario"
    mandatory
    color="deep-purple"
    class="d-flex justify-center mb-3"
  >
    <v-btn value="Cliente">Cliente</v-btn>
    <v-btn value="Negociante">Negociante</v-btn>
  </v-btn-toggle>

  <p class="text-center text-caption">
    {{ tipousuario === 'Cliente'
        ? 'Explora negocios y deja reseñas'
        : 'Publica tu negocio y productos' }}
  </p>
</div>

              <v-alert
                v-if="error"
                type="error"
                variant="tonal"
                density="compact"
                class="mt-4 mb-3"
              >
                {{ error }}
              </v-alert>

              <v-alert
               v-if="exito"
               type="success"
               variant="tonal"
               density="compact"
               class="mb-3"
              >
  {{ exito }}
</v-alert>

              <v-btn
                class="button mt-4"
                type="submit"
                block
                size="large"
                rounded
                :loading="cargando"
              >
                Crear Cuenta
              </v-btn>

            </v-form>
          </v-card-text>

        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '@/api'

const router = useRouter()

const formRef     = ref<any>(null)
const usuario     = ref<string>('')
const correo      = ref<string>('')
const contrasenna = ref<string>('')
const tipousuario = ref<string>('Cliente')
const mostrarPass = ref<boolean>(false)
const cargando    = ref<boolean>(false)
const error       = ref<string>('')
const exito       = ref<string>('')

async function hacerRegistro() {
  error.value = ''
  exito.value = ''

  const { valid } = await formRef.value.validate()
  if (!valid) return

  cargando.value = true

  try {
    const { data } = await apiClient.post('/auth/registro', {
      nombreusuario: usuario.value,
      contrasenna: contrasenna.value,
      correo: correo.value,
      tipousuario: tipousuario.value
    })

    if (data.exito) {
      exito.value = data.mensaje

      // Esperar 1.5 segundos y redirigir al login
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      error.value = data.mensaje
    }
  } catch (e) {
    error.value = 'Error al conectar con el servidor'
    console.error(e)
  } finally {
    cargando.value = false
  }
}
</script>

<style scoped>
.cont-card {
  background-color: #EDE9FE;
}

.cont-card{
    background-color: #EDE9FE;
}

.button {
  background-color: #4C1D95;
  color: #FFFFFF;
}

.btnAtras {
  background-color: #4C1D95;
  color: #FFFFFF;
}
</style>