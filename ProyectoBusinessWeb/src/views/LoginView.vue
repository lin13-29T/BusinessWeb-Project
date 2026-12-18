<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center" class="fill-height">
      <v-col cols="12" sm="6" md="4" lg="3">
        <v-card
          class="pa-4 login-card d-flex flex-column justify-center"
          elevation="8"
        >
          <v-card-title class="text-center text-h5 font-weight-bold mb-4">
            BusinessWeb
          </v-card-title>
          <v-card-subtitle class="text-center mb-4">
            Inicia sesión para continuar
          </v-card-subtitle>

          <v-card-text>
            <v-form @submit.prevent="hacerLogin" ref="formRef">
              <v-text-field
                class="mt-2 mb-2"
                v-model="usuario"
                label="Usuario"
                prepend-inner-icon="mdi-account"
                variant="outlined"
                :rules="[v => !!v || 'El usuario es obligatorio']"
                required
              />

              <v-text-field
                 class="mt-2 mb-2"
                v-model="contrasenna"
                label="Contraseña"
                prepend-inner-icon="mdi-lock"
                :type="mostrarPass ? 'text' : 'password'"
                :append-inner-icon="mostrarPass ? 'mdi-eye-off' : 'mdi-eye'"
                @click:append-inner="mostrarPass = !mostrarPass"
                variant="outlined"
                :rules="[v => !!v || 'La contraseña es obligatoria']"
                required
              />

              <v-alert
                v-if="error"
                type="error"
                variant="tonal"
                density="compact"
                class="mb-3"
              >
                {{ error }}
              </v-alert>

              <v-btn
                class="button mt-2 mb-8"
                type="submit"
                color="primary"
                block
                size="large"
                rounded
                :loading="cargando"
              >
                Iniciar sesión
              </v-btn>
            </v-form>

            <!-- Link a registro -->
            <div class="mt-2 text-center">
             <span class=" text-body-2 ">¿No tienes cuenta aún?</span>
            </div>
            <div class=" text-center mt-4">
              <router-link to="/registro" class="link text-primary ml-1 font-weight-bold">
                Regístrate
              </router-link>
            </div>
          </v-card-text>
        </v-card>

        <p class="text-center text-caption mt-4">
          Proyecto BusinessWeb · 2026
        </p>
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
const contrasenna = ref<string>('')
const mostrarPass = ref<boolean>(false)
const cargando    = ref<boolean>(false)
const error       = ref<string>('')

async function hacerLogin() {
  error.value = ''

  // Validar el formulario
  const { valid } = await formRef.value.validate()
  if (!valid) return

  cargando.value = true

  try {
    // 🔌 Llamada al backend real
    const { data } = await apiClient.post('/auth/login', {
      nombreusuario: usuario.value,
      contrasenna: contrasenna.value
    })

    if (data.exito) {
      // Guardar sesión en localStorage
      localStorage.setItem('usuario', JSON.stringify({
        nombreusuario: data.nombreusuario,
        tipousuario: data.tipousuario,
        correo: data.correo
      }))
      router.push('/')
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
.login-card {
  width: 100%;
  max-width: 340px;
  min-height: 480px;
  margin: 0 auto;
}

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

.link{
  color: #4C1D95;
}
</style>