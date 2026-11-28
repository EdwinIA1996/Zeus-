# ZEUS – Proyecto Android inicial

Proyecto de prueba para compilar una APK con GitHub Actions.

## Funciones de esta primera prueba
- Botón para iniciar reconocimiento de voz en español.
- Respuesta hablada básica.
- Programación de una alarma de prueba a un minuto.
- Compilación de APK debug mediante GitHub Actions.

## Limitaciones
Esta versión NO tiene activación permanente por «Hola ZEUS», ni consulta meteorológica, ni escucha en segundo plano. El reconocimiento usa el servicio de voz disponible en el teléfono y puede requerir conexión a internet. La alarma exacta puede requerir autorización del sistema.

## Compilar
Sube todo el contenido del proyecto a la raíz de un repositorio GitHub y abre Actions. Ejecuta «Construir APK ZEUS» o espera a que termine el flujo al subir cambios. Descarga el artefacto `ZEUS-debug-apk`.
