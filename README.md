# 🚗 Sistema de Gestión de Alquiler de Vehículos

**Proyecto Final - Programación II** **Estudiante:** Sergio Dario Moyano  
**Tecnologías:** Java 21, JavaFX, NetBeans, FXML.

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?style=for-the-badge&logo=javafx)

---

## 📝 Descripción del Proyecto
Este software permite la gestión integral de una flota de vehículos para alquiler. El sistema aplica estrictamente los pilares de la **Programación Orientada a Objetos (POO)** para administrar diferentes tipos de rodados, controlando su estado, kilometraje y facturación de manera eficiente.

### ✨ Características Principales:
* **Gestión CRUD:** Alta, baja y modificación de vehículos con validación de patentes únicas.
* **Filtrado Avanzado:** Búsqueda dinámica por categorías (Auto, Moto, Camioneta) y estados mediante interfaz visual reactiva.
* **Procesamiento de Alquiler:** Generación de tickets con cálculo automático de costos según días y tipo de vehículo.
* **Persistencia Multiformato:** Implementación de lectura y escritura de datos en **CSV, JSON y archivos binarios (.DAT)**.

---

## 🛠️ Arquitectura del Sistema
El proyecto sigue una estructura organizada por capas para facilitar el mantenimiento y la escalabilidad:

* **Models:** Jerarquía de clases con `Vehiculo` como clase abstracta, y especializaciones en `Auto`, `Moto` y `Camioneta`.
* **Views:** Definición de interfaces gráficas mediante archivos FXML.
* **Controllers:** Lógica de control que vincula la vista con los modelos de datos.
* **Utilities:** Clases genéricas y utilitarias para la gestión de archivos (CSV, JSON, Serialización).
* **Interfaces:** Definición de contratos para comportamientos comunes como `ICambiarEstado` y `ISerializableCsv`.

---

## 🚀 Instrucciones de Uso

### 1. Requisitos Previos
* **Java JDK 21** o superior.
* **JavaFX SDK 21** (debe estar configurado en las librerías del proyecto).
* **NetBeans IDE**.

### 2. Ejecución
1.  Clonar o descargar el proyecto.
2.  Abrir en NetBeans.
3.  Realizar un **"Clean and Build"** para asegurar la correcta vinculación de dependencias.
4.  Ejecutar la clase `Main`.

### 3. Configuración de VM
Para asegurar el correcto funcionamiento de la interfaz gráfica, incluya la siguiente **VM Option**:
`--enable-native-access=javafx.graphics`

---

## 💾 Persistencia de Datos
El sistema genera y administra los siguientes archivos en la carpeta `src/Files/`:

<details>
<summary><b>Ver detalles de archivos</b></summary>

* **CSV (`vehiculos.csv`):** Base de datos principal sincronizada.
* **JSON (`vehiculos.json`):** Formato estructurado para intercambio de datos.
* **DAT:** Archivos binarios para backups de seguridad.
* **TXT:** Reportes de flota legibles para el usuario.

</details>


details>
<summary>📄 <b>Ver Reporte de Flota Generado (vehiculos.txt)</b></summary>

<br>

```text
==========================================
      REPORTE DE FLOTA - 2026-04-15
==========================================
Tipo de vehículo:         AUTO
Marca y Modelo:           Toyota Corolla
Patente:                  AE123FG
Cantidad de Puertas:      5
Estado Actual:            ALQUILADO

------------------------------------------
Tipo de vehículo:         AUTO
Marca y Modelo:           Volkswagen Gol Trend
Patente:                  AD456HI
Cantidad de Puertas:      5
Estado Actual:            DISPONIBLE

------------------------------------------
Tipo de vehículo:         CAMIONETA
Marca y Modelo:           Toyota Hilux
Patente:                  AF789JK
Cantidad de Puertas:      4
Estado Actual:            ALQUILADO

------------------------------------------
Tipo de vehículo:         CAMIONETA
Marca y Modelo:           Ford Ranger
Patente:                  AE012LM
Cantidad de Puertas:      5
Estado Actual:            DISPONIBLE

------------------------------------------
Tipo de vehículo:         AUTO
Marca y Modelo:           Toyota Etios
Patente:                  ABC333
Cantidad de Puertas:      5
Estado Actual:            DISPONIBLE

------------------------------------------
Tipo de vehículo:         AUTO
Marca y Modelo:           Chevrolet Etios
Patente:                  ABC 222 ZZ
Cantidad de Puertas:      4
Estado Actual:            DISPONIBLE

------------------------------------------
Tipo de vehículo:         CAMIONETA
Marca y Modelo:           Renault Kangoo
Patente:                  ELG145
Cantidad de Puertas:      4
Estado Actual:            DISPONIBLE

------------------------------------------
Total de vehículos en el reporte: 7

```
</details>

<details>
<summary>🔧 <b>Ver Respaldo en Formato JSON (vehiculos.json)</b></summary>

<br>

```json
[
  {
    "marca": "Ford",
    "tipo": "CAMIONETA",
    "estadoVehiculo": "DISPONIBLE",
    "kilometros": "55000.0",
    "cantidadDePuertas": "4",
    "modelo": "Ranger",
    "patente": "AE012LM",
    "fechaAlquiler": ""
  },
  {
    "marca": "Toyota",
    "tipo": "AUTO",
    "estadoVehiculo": "DISPONIBLE",
    "kilometros": "45000.0",
    "cantidadDePuertas": "4",
    "modelo": "Corolla",
    "patente": "AE123FG",
    "fechaAlquiler": ""
  },
  {
    "marca": "Chevrolet",
    "tipo": "AUTO",
    "estadoVehiculo": "DISPONIBLE",
    "kilometros": "35000.0",
    "cantidadDePuertas": "5",
    "modelo": "Etios",
    "patente": "ABC 222 ZZ",
    "fechaAlquiler": ""
  }
]
```
</details>





---

## 🖼️ Capturas de Pantalla

| Pantalla Principal | Agregar / Editar Vehículo |
| :---: | :---: |
| ![Pantalla Principal](img/MainView.png) | ![Agregar Vehículo](img/Agregar-EditarVehiculo.png) |

| Procesar Alquiler | Ticket Final |
| :---: | :---: |
| ![Procesar Alquiler](img/ProcesarAlquiler.png) | ![Ticket Final](img/TicketFinal.png) |

---


## 📐 Diagrama UML
El diseño de clases y sus relaciones (herencia e interfaces) se detalla en el diagrama técnico:

![Diagrama UML](img/DiagramaUML.png)

---


