<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const estaLogueado = ref<boolean>(false)

function verificarSesion() {
  estaLogueado.value = !!localStorage.getItem('usuario')
}

onMounted(verificarSesion)

watch(() => route.fullPath, verificarSesion)

function verificarUsuario(){
  usuario.getItem(tipousuario)
}

</script>

<template>
  <v-app class="body">
    
    <!-- Aquí se renderizan las vistas -->
    <v-main class="ma">
      <router-view />
    </v-main>

       <!-- Barra inferior: solo si está logueado -->
    <v-bottom-navigation
      v-if="estaLogueado"
      class="bar"
      color="primary"
      grow
      mandatory
    >
      <v-btn to="/" value="inicio">
        <v-icon>mdi-home</v-icon>
        <span>Inicio</span>
      </v-btn>

      <v-btn to="/negocios" value="negocios">
        <v-icon>mdi-store</v-icon>
        <span>Negocios</span>
      </v-btn>

      <v-btn to="/promociones" value="promociones">
        <v-icon>mdi-newspaper</v-icon>
        <span>Promociones</span>
      </v-btn>

      <v-btn to="/perfil" value="promociones">
        <v-icon>mdi-newspaper</v-icon>
        <span>Perfil</span>
      </v-btn>
    </v-bottom-navigation>
  </v-app>
</template>

<style scoped>
 .bar{
   background-color:  #4C1D95;
   color: #FFFFFF;
 }

 .btnAtras {
  background-color: #4C1D95;
  color: #FFFFFF;
}

  .body{
     background-color: #EDE9FE;
  }
</style>