# Historial de cambios

## 3.0.1 (5)

Se corrige un fallo que impedía abrir la aplicación al iniciar la versión optimizada.

### Cambios de la versión 3.0 (4) incluidos en 3.0.1

### Novedades para Google Play

```text
<es-ES>
• Calcula la letra del DNI y del NIE sin perder los ceros iniciales.
• Comprueba el DNI, el NIE y el NIF de entidades (antes CIF) en un solo campo.
• Pega números con puntos, espacios o guiones y copia el resultado completo o solo la letra.
• Consulta ejemplos paso a paso en la nueva guía.
• Disfruta del modo oscuro y de una validación que se actualiza al editar el número.
</es-ES>
```

### Compatibilidad y mantenimiento

- La aplicación requiere Android 7.0 (API 24) o posterior y se dirige a Android 16 (API 36).
- Se renovó la interfaz con Jetpack Compose y Material 3.
- Se actualizó Google Mobile Ads y se integró la gestión del consentimiento con Google UMP.
- Los banners solo aparecen cuando hay un resultado. Se limitó la frecuencia del intersticial al iniciar otro cálculo de DNI y se añadió un anuncio nativo a la guía.
- Se añadieron pruebas de cálculo, validación, interfaz y frecuencia de anuncios.

## Versiones anteriores

Las fechas corresponden a los cambios registrados en Git.

### 2.1 (3) — 2023-10-08

- Se añadió un anuncio intersticial al cálculo del DNI.

### 2.0 (2) — 2023-08-29

- Se actualizó la aplicación para Android 13 (API 33) y se incorporó Google Mobile Ads 22.3.0.

### 1.0 (1) — 2020-07-29

- Primera versión con cálculo de la letra del DNI y validación del documento.
