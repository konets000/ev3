# App Cuenta Corriente – Evaluación Sumativa U3

## 1. Descripción

Este proyecto continúa la aplicación de Cuenta Corriente de las evaluaciones anteriores y agrega:

- Abonos y cargos con validación de cantidades.
- Registro de los últimos diez movimientos.
- Validación estricta de fechas reales con formato `DD/MM/YYYY`.
- Lectura segura de números desde consola.
- Manejo de excepciones con `try`, `catch` y `finally`.
- Excepciones personalizadas organizadas en un módulo Maven independiente.
- Herencia, polimorfismo, abstracción, encapsulamiento e interfaz.

Se utiliza **Java 17**. El enunciado original mezcla nombres de excepciones de C# con instrucciones y estructura Java. Para mantener la continuidad del proyecto, se implementó en Java y se usan sus equivalentes:

| Nombre que aparece en el enunciado C# | Nombre correcto en Java |
|---|---|
| `NullReferenceException` | `NullPointerException` |
| `IndexOutOfRangeException` | `ArrayIndexOutOfBoundsException` |
| Error de conversión numérica | `NumberFormatException` |
| Error de fecha | `DateTimeParseException` |

## 2. Estructura del proyecto

```text
AppCuentaCorriente-U3/
├── excepciones-lib/
│   └── src/main/java/cl/appcuentacorriente/excepciones/
│       ├── ReglaNegocioException.java
│       ├── CantidadNegativaException.java
│       ├── DatoObligatorioException.java
│       └── FechaInvalidaException.java
├── app-cuenta-corriente/
│   └── src/main/java/cl/appcuentacorriente/
│       ├── app/
│       │   ├── Main.java
│       │   └── excepciones/OpcionMenuInvalidaException.java
│       ├── cuentas/CuentaCorriente.java
│       ├── movimientos/
│       │   ├── Movimiento.java
│       │   ├── Abono.java
│       │   ├── Cargo.java
│       │   ├── TipoMovimiento.java
│       │   └── Describible.java
│       └── validacion/
│           ├── ValidadorFecha.java
│           ├── ValidadorCantidad.java
│           └── ValidadorArreglo.java
├── ejemplo-consumidor/       # Segunda aplicación que reutiliza excepciones-lib
├── dist/                     # JAR compilados
└── pom.xml                   # Proyecto Maven multi-módulo
```

La biblioteca `excepciones-lib` no contiene reglas de la cuenta corriente. Por eso puede incorporarse a otros sistemas que necesiten manejar excepciones de negocio.

## 3. Requisitos y ejecución

Se necesita un JDK 17 o superior y Maven.

Desde la carpeta raíz del proyecto, instalar y compilar todos los módulos:

```bash
mvn clean install
```

Después, iniciar la aplicación desde Maven:

```bash
mvn -pl app-cuenta-corriente exec:java
```

Para demostrar que la biblioteca de excepciones puede utilizarse desde otra aplicación independiente:

```bash
mvn -pl ejemplo-consumidor exec:java
```

También se incluye una versión ejecutable ya compilada. Mantenga los tres JAR dentro de la carpeta `dist` y ejecute desde la raíz del proyecto:

```bash
java -jar dist/app-cuenta-corriente-1.0.0.jar
```

La aplicación primero muestra pruebas automáticas y después abre un menú interactivo. En el menú se puede crear una cuenta, abonar, cargar, consultar saldo y revisar el historial. Para ejecutar solamente las pruebas automáticas, sin abrir el menú, use `java -jar dist/app-cuenta-corriente-1.0.0.jar --demo-only`. El consumidor independiente se puede probar con `java -jar dist/ejemplo-consumidor-1.0.0.jar`.

## 4. Decisiones de diseño

### Cuenta y constructores

`CuentaCorriente` incluye `numeroCuenta`, `titular` y `saldo`. Se interpreta que el número de cuenta es obligatorio porque el enunciado indica que “el titular y el número serán obligatorios”, aunque la lista original de atributos solo menciona titular y saldo. El saldo se inicializa en cero cuando se usa el constructor sin saldo o se entrega `null`.

Los atributos son privados. El número de cuenta es inmutable (`final`) y se consulta mediante su getter; el titular y el saldo cuentan con getters y setters. El setter de saldo impide guardar un valor negativo.

### Abonos, cargos e historial

- `abonar(cantidad)` y `cargar(cantidad)` utilizan la fecha actual.
- También existen las versiones sobrecargadas `abonar(cantidad, fecha)` y `cargar(cantidad, fecha)`.
- Una cantidad negativa genera `CantidadNegativaException`; tanto el abono como el cargo son rechazados sin modificar el saldo.
- El constructor y el setter rechazan un saldo inicial o asignado inferior a cero mediante `ReglaNegocioException`.
- Un cargo superior al saldo deja el saldo en cero, de acuerdo con la regla de la evaluación 1. El historial conserva el monto solicitado para que quede constancia de la operación intentada.
- El arreglo se inicializa al crear la cuenta y almacena como máximo diez movimientos. Cuando llega el movimiento número once, se descarta el más antiguo.
- `getMovimientos()` devuelve una copia del arreglo, no la estructura interna, para proteger el encapsulamiento.

### Fecha

`ValidadorFecha` usa `LocalDate` y un `DateTimeFormatter` con resolución estricta. Así, `31/04/2026`, `29/02/2025` o `13-12-2026` son rechazadas. Una fecha como `13/12/2026` es aceptada. En el patrón Java se utiliza `dd/MM/uuuu`: `uuuu` representa el año calendario para análisis estricto; `YYYY` en Java representa el año basado en semanas y no es el patrón adecuado para este caso.

## 5. Pilares de la programación orientada a objetos

1. **Abstracción:** `CuentaCorriente` presenta operaciones relevantes (`abonar`, `cargar`, `getSaldo`) sin exponer los detalles internos del arreglo. `Movimiento` representa el concepto común de movimiento, sin ser una operación concreta.
2. **Encapsulamiento:** los atributos de las clases son `private`. El acceso se controla mediante métodos públicos. Por ejemplo, `setSaldo` evita asignar saldos negativos y `getMovimientos` entrega una copia del historial.
3. **Herencia:** `Abono` y `Cargo` heredan de `Movimiento`. Sus constructores llaman a `super(...)` para inicializar la parte común de la clase base.
4. **Polimorfismo:** el arreglo `Movimiento[]` puede contener objetos `Abono` y `Cargo`. Al llamar `describir()`, Java ejecuta la implementación de la subclase correspondiente.

La interfaz `Describible` define el contrato `describir()`. Cualquier clase que la implemente se compromete a proporcionar esa operación.

## 6. Modificadores utilizados

- `public`: permite utilizar clases y métodos desde otros paquetes.
- `private`: limita el acceso a los atributos y métodos internos de una clase.
- `protected`: se utiliza en el constructor de `Movimiento` para que las subclases puedan inicializar la clase base.
- `final`: impide reasignar referencias o valores que deben permanecer constantes, como el número de cuenta y el arreglo de historial.
- `static`: permite definir constantes y métodos asociados a la clase, como el máximo de movimientos y el validador de fechas.
- `abstract`: indica que `Movimiento` es una clase base incompleta que debe especializarse.

`this` identifica el atributo o método del objeto actual; por ejemplo, `this.saldo = nuevoSaldo`. `super` permite invocar el constructor de la superclase; por ejemplo, `super(TipoMovimiento.ABONO, fecha, cantidad)`.

## 7. Errores y excepciones

### Diferencia entre error sintáctico, lógico y excepción

- **Error sintáctico:** incumple las reglas del lenguaje y evita que el programa compile. Ejemplo deliberadamente incorrecto: `int saldo = 100` (falta `;`). Este ejemplo se documenta como comentario y no se ejecuta, porque impediría compilar el proyecto.
- **Error lógico:** el código compila y se ejecuta, pero produce un resultado incorrecto. Ejemplo: poner `if (cantidad < saldo) saldo = 0;` dentro de un cargo vaciaría la cuenta incluso cuando hay fondos suficientes. La condición correcta debe calcular `Math.max(0, saldo - cantidad)`. `Main` ejecuta ambos cálculos con saldo $100 y cargo $30: el defectuoso devuelve $0 y el corregido $70.
- **Excepción:** ocurre durante la ejecución y representa una situación anómala que puede capturarse y manejarse. Por ejemplo, convertir `"texto"` a entero provoca `NumberFormatException`.

### Excepción genérica y específica

`Exception` es una superclase amplia. Puede capturar muchas excepciones diferentes, pero no describe por sí sola la causa concreta. `ArrayIndexOutOfBoundsException` es más específica: indica que se intentó acceder a una posición inexistente de un arreglo.

En `Main` se ejecuta el mismo acceso inválido dos veces: primero con `catch (ArrayIndexOutOfBoundsException ...)` y después con `catch (Exception ...)`. Así se observa que ambos bloques pueden capturar el mismo problema, pero el primero identifica la causa concreta. El orden importa: las excepciones específicas deben capturarse antes que la clase general. Si `catch (Exception ...)` estuviera primero, Java produciría un **error de compilación** en el `catch` específico posterior, porque esa excepción ya habría sido capturada por el bloque anterior.

### Niveles de excepciones demostrados

Estas categorías son una clasificación didáctica por origen y responsabilidad; no son tres jerarquías oficiales distintas de Java.

- **Del sistema / plataforma Java:** `NullPointerException`, `ArrayIndexOutOfBoundsException` y `NumberFormatException`. `Main` provoca y captura ejemplos de las tres. La referencia nula demostrada es de tipo `Movimiento[]`; la clase `CuentaCorriente` protege su propio arreglo, que se inicializa en el constructor. La prueba de conversión utiliza `convertirEntero`, el mismo método auxiliar que utiliza `leerEntero` para procesar las entradas del menú.
- **De la aplicación:** `OpcionMenuInvalidaException` es una excepción propia de la capa de presentación (extiende `IllegalArgumentException`) y se lanza y captura cuando se intenta usar una opción numérica fuera del rango admitido por el menú. `ValidadorArreglo` también valida referencias e índices antes de acceder al historial.
- **De negocio:** `CantidadNegativaException`, `DatoObligatorioException` y `FechaInvalidaException` expresan reglas propias de una cuenta corriente. Las pruebas automáticas provocan y capturan estos casos.

### Excepciones personalizadas

`ReglaNegocioException` es la clase base de las excepciones de negocio. Las excepciones más concretas heredan de ella. Esto permite capturarlas individualmente o capturarlas en conjunto mediante `catch (ReglaNegocioException excepcion)`.

Estas clases están en el módulo independiente `excepciones-lib`, que Maven empaqueta como un archivo JAR. La reutilización se demuestra en el módulo independiente `ejemplo-consumidor`: esa segunda aplicación importa y utiliza `CantidadNegativaException` y `ReglaNegocioException`, pero no depende de `CuentaCorriente` ni de las clases del cajero automático. En un proyecto externo basta con agregar la dependencia `cl.appcuentacorriente:excepciones-lib:1.0.0` y publicar el JAR en un repositorio Maven o instalarlo en el repositorio local.

La aplicación también define `OpcionMenuInvalidaException` en su propio módulo, porque una opción inexistente es un problema de interacción con el menú y no una regla reutilizable de la biblioteca de negocio. `ValidadorCantidad` centraliza la regla de no aceptar cantidades negativas; por eso la interfaz puede validarlas antes de solicitar la fecha y la clase `CuentaCorriente` reutiliza la misma comprobación. `ValidadorArreglo` centraliza la validación de referencias e índices, y es utilizado por la cuenta y por las pruebas automáticas.

## 8. Casos probados en Main

La demostración automática muestra:

1. Creación de una cuenta con saldo inicial.
2. Abono y cargo exitosos.
3. Cargo mayor al saldo, que deja el saldo en cero.
4. Abono negativo y cargo negativo, ambos rechazados sin modificar el saldo.
5. Intento de crear una cuenta con saldo inicial negativo, rechazado por la regla de negocio.
6. Fecha inexistente, rechazada por el validador.
7. Texto en vez de número, procesado por `convertirEntero`, el mismo método usado por la lectura del menú, y capturado como `NumberFormatException`.
8. Doce movimientos para comprobar que solo se conservan los diez últimos.
9. Acceso fuera de rango mediante `CuentaCorriente.obtenerMovimiento()`, capturado por `IndexOutOfBoundsException`.
10. Acceso a un arreglo `Movimiento[]` nulo, capturado mediante `NullPointerException`; el arreglo interno de una cuenta se comprueba y se inicializa desde el constructor.
11. Formato de fecha incorrecto (`13-12-2026`) y fecha inexistente (`30/02/2026`).
12. Una opción de menú numérica, pero no permitida, que dispara `OpcionMenuInvalidaException`, propia de la aplicación.
13. Un ejemplo ejecutable de error lógico: compara un cálculo de saldo defectuoso con el resultado correcto. El ejemplo sintáctico sigue documentado como comentario, ya que un error sintáctico impediría compilar el programa.
14. Validación de un arreglo nulo mediante `ValidadorArreglo`, el mismo validador utilizado por `CuentaCorriente`; además, se demuestra la `NullPointerException` que ocurriría al acceder directamente a la referencia sin validarla. El arreglo interno de la cuenta es `final` y se inicializa en el constructor, por lo que exponerlo para forzarlo a `null` debilitaría innecesariamente el encapsulamiento.
15. Las operaciones interactivas validan una cantidad negativa antes de solicitar la fecha, evitando pedir información adicional cuando la operación ya es inválida.
16. Bloques `finally` en las pruebas y en las operaciones reales de abono y cargo, para registrar el término del proceso tanto si hay éxito como si se captura un error.
17. El módulo `ejemplo-consumidor` importa y utiliza la biblioteca de excepciones desde otra aplicación.

Los archivos de salida de ejecuciones anteriores y las clases compiladas intermedias no se incluyen en la entrega. Así se evita que registros obsoletos se confundan con el comportamiento de los JAR incluidos en `dist`.

Después de esas pruebas, el menú permite introducir valores reales y comprobar el comportamiento de la aplicación.
