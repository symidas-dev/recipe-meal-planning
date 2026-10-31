# 🗺️ Índice Maestro: Proyecto P20 (Recipe and Meal Planning)

> **Asignatura:** Rapid Development of Java Applications Using Programming Frameworks  
> **Institución:** Algebra Bernays University — Curso Académico 2026/27  
> **Estudiante:** Javier Liaño Rioz  
> **Proyecto:** P20 — Recipe and Meal Planning  

Este documento organiza y clasifica la arquitectura técnica, los requerimientos obligatorios para la entrega final y las ideas secundarias registradas como issues.

---

## 📁 1 📋 ESPECIFICACION/ (Obligatorio)
Marco académico, especificación técnica oficial y metodología conceptual:
- [[1.1 Especificacion P20]]: Requisitos del tema P20 (modelo de agregados, raciones, nutrición, IA y los 7 Learning Outcomes LO1–LO7).
- [[1.2 Plan Director de Desarrollo de Software]]: Metodología en 8 fases de ingeniería (del modelo conceptual a producción).

---

## 📁 2 👤 CASOS DE USO/ (Obligatorio)
Requisitos funcionales, jerarquía de roles e interacciones de usuario:
- [[2.1 Casos de Uso del Sistema]]: Especificación de actores (`Viewer`, `Planner`, `Admin`), diagramas UML modulares y matriz de trazabilidad con la rúbrica oficial.
- [[2.2 Caso de Uso Gestion del Recetario]]: Ciclo de vida de recetas, precomputación nominal y validación DFS.
- [[2.3 Caso de Uso Escalado Dinamico de Raciones]]: Algoritmo en memoria de escalado continuo, sub-linealidad de especias y termodinámica.
- [[2.4 Caso de Uso Gestion del Menu Semanal]]: Pizarra semanal, balance acumulado y consolidación histórica inmutable.
- [[2.5 Caso de Uso Asignacion de Casillas del Menu]]: Ocupación temporal, comensales reales y resolución de despensa (auto/manual).
- [[2.6 Caso de Uso Ingesta y Aprovisionamiento en Despensa]]: Escaneo EAN-13, OCR de tickets, cola FIFO y recálculo acotado.
- [[2.7 Caso de Uso Consolidacion de Lista de la Compra]]: Pipeline de demanda neta, deducción de stock y redondeo discreto CEILING.
- [[2.8 Caso de Uso Catalogo Canonico de Ingredientes]]: Vocabulario universal semilla (BEDCA/USDA), autocompletado y bajas lógicas.

---

## 📁 3 🏗️ ARQUITECTURA/ (Obligatorio)
Diseño estructural del software y cumplimiento de principios SOLID en Spring Boot 4.1:
- [[3.1 Arquitectura de Paquetes y Reglas SOLID]]: Distribución en capas (`presentation`, `service`, `domain`, `repository`), regla de dependencias y decisiones acordadas.
- [[3.2 Sistema de Diseño Frontend y Experiencia de Usuario]]: Tokens de color, codificación semántica de macros, tipografía, principios de interacción y erradicación de AI-slop.
- [[3.3 Arquitectura de Vistas Web y Flujos de Navegación]]: Matriz de controladores y rutas web, orquestación Thymeleaf SSR, patrón POST-Redirect-GET y fragmentos de layout.

---

## 📁 4 📦 DOMINIO Y DATOS/ (Obligatorio)
Ontología culinaria, entidades de persistencia y metrología física:
- [[4.1 Modelo de Dominio P20]]: Agregados (`Recipe`, `RecipeIngredient`, `Menu`, `WeeklyPlan`, `RawIngredient`) y sus cardinalidades.
- [[4.2 Nucleo Inmutable de Tipos]]: Value Objects inmutables implementados en Java (`MeasuredQuantity`, `ScalingFactor`, `NutritionalInformation`, `Servings`).
- [[4.3 Normalizacion en Insercion]]: Algoritmo de cálculo de masa canónica (`canonicalGrams`) en tiempo de escritura.
- [[4.4 Escalado de Unidades Discretas]]: Comportamiento de escalado continuo en recetas frente al redondeo al entero superior (`CEILING`) para aprovisionamiento.
- [[4.5 Ciclo de Vida y Transaccionalidad de Calorias]]: Ciclo de vida completo, frontera transaccional (@Transactional) y eventos de recálculo en cascada para calorías y macros.
- [[4.6 Resolucion Ambiguedad de Ingredientes y Escaneo EAN]]: Resolución de marcas comerciales vs. genéricos, inmutabilidad por ID y catálogo automático vía Open Food Facts API (EAN-13 / OCR).
- [[4.7 Lista Dinamica de Requisitos Semanales y Cola FIFO de Lotes]]: Cola FIFO de aprovisionamiento en despensa, reemplazo automático al agotarse y recálculo nutricional acotado O(1) con discriminación de subrecetas cocinadas frente a gastadas.
- [[4.8 Desacoplamiento Ontologico de Ingrediente Teorico y Proveedor Fisico]]: Inversión de dependencias culinaria, desacoplamiento entre el contrato conceptual de receta y su instanciación física (marcas comerciales, genéricos o subreceta casera).
- [[4.9 Vinculacion Semantica de Productos y Codigos de Barras]]: Clasificación determinista mediante taxonomías estandarizadas (categories_tags), caché relacional de EAN-13 y confirmación asistida en un click (Human-in-the-Loop).

---

## 📁 5 💡 ANALISIS AVANZADOS/ (Obligatorio / Núcleo Técnico)
Resolución de retos algorítmicos, rendimiento e interfaces del núcleo del proyecto:
- [[5.1 Analisis Recetas Ciclicas]]: Solución al problema de masa madre y fermentos mediante grafos acíclicos dirigidos (DAG) y doble vía en el catálogo.
- [[5.2 Escalado Algoritmico y Reglas de Negocio en Cocina]]: Límites del escalado lineal ingenuo, función cóncava sub-lineal para especias/sal y termodinámica de cocción.
- [[5.3 Motor de Consolidacion de Lista de la Compra]]: Pipeline determinista en 4 fases para la agregación semanal, demanda neta deducida de despensa y redondeo CEILING.
- [[5.4 Requisitos No Funcionales Rendimiento]]: Precomputación en escritura para lecturas instantáneas $O(1)$ e indexación B-Tree en SQL.
- [[5.5 Especificacion API REST]]: Contratos de endpoints, códigos HTTP y formato de errores RFC 7807 (`ProblemDetail`).

---

## 📁 6 🐙 GITHUB ISSUES/ (Ideas Secundarias / Roadmap Futuro)
Mejoras de producto e ideas avanzadas derivadas de nuestras conversaciones:
- [[Issue 01 - Domestic Pantry Inventory]]: Deducción de stock en casa (`PantryItem`) para obtener la lista de la compra neta real.
- [[Issue 02 - Retail Package Optimization]]: Sugerencia de paquetes de venta de supermercado (`standardPackageSize`) y gestión de excedente.
- [[Issue 03 - Cost Estimation and Homemade Comparison]]: Comparador de coste y tiempo entre elaborar salsa casera o comprar un bote en tienda.
- [[Issue 04 - Allergen Inheritance Engine]]: Detección recursiva de trazas de alérgenos heredadas por subrecetas.
- [[Issue 05 - Consolidated Grocery Item Value Object]]: Value Object de salida (`GroceryItem`) para consolidar líneas de la compra.
- [[Issue 06 - AI Vision Nutritional Label Scanner]]: Escaneo OCR con IA multimodal para extraer automáticamente calorías y macros desde una foto de la etiqueta.
- [[Issue 07 - Crowdsourced Community Food Catalog]]: Catálogo colaborativo comunitario (estilo Open Food Facts) para compartir ingredientes registrados y descubrir recetas públicas.
- [[Issue 08 - Personal AI Agent Bridge API]]: API puente para agentes de IA personales (Hermes/OpenClaw) con generación de tokens y modo de aprobación humana (*Human-in-the-Loop*).
- [[Issue 09 - Supermarket Receipt OCR Scanner for Bulk Grocery Ingestion]]: Ingesta masiva de compras mediante escaneo OCR de tickets de supermercado para alimentar la cola FIFO.
- [[Issue 10 - Proprietary Food and Barcode Catalog with Crowdsourced Fallback]]: Base de datos propia de alimentos con trazabilidad de datos por defecto (BEDCA) vs. verificados en etiqueta, crowdsourcing y API pública Open Data B2B.
- [[Issue 11 - Social Media Recipe Ingestion and AI Extraction Engine]]: Ingesta y extracción automática de recetas desde redes sociales (Instagram Reels, TikTok, YouTube) mediante scraping, transcripción de voz (Whisper) y normalización estructurada con IA.

---

## 💻 7. Repositorio de Código Fuente
El código ejecutable, la configuración Maven y las pruebas unitarias residen en:
- `recipe-meal-planning/`: Proyecto Spring Boot 4.1 con documentación formal en inglés (`README.md`, glosario y ADRs).
