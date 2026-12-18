import axios from 'axios'

const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

apiClient.interceptors.response.use(
  (res) => res,
  (error) => {
    // 1) Error de red / servidor caído / CORS
    if (!error.response) {
      return Promise.reject({
        code: 'NETWORK_ERROR',
        message: 'No se pudo conectar con el servidor. Revisa tu conexión.',
        detail: error.message,
        fieldErrors: null
      })
    }

    const { status, data } = error.response

    // 2) Backend devuelve nuestro ErrorResponse (code + message)
    if (data && data.code && data.message) {
      return Promise.reject(data)
    }

    // 3) Fallback por status HTTP
    const fallback = {
      400: 'La petición no es válida.',
      401: 'Tu sesión ha caducado. Vuelve a iniciar sesión.',
      403: 'No tienes permiso para esta acción.',
      404: 'El recurso solicitado no existe.',
      409: 'Ya existe un registro con esos datos.',
      422: 'Los datos enviados no son válidos.',
      500: 'Error interno del servidor. Inténtalo más tarde.',
      503: 'Servicio no disponible temporalmente.'
    }
    return Promise.reject({
      code: `HTTP_${status}`,
      message: fallback[status] || 'Ha ocurrido un error inesperado.',
      detail: data?.message || data?.error || error.message,
      fieldErrors: null
    })
  }
)

export default apiClient