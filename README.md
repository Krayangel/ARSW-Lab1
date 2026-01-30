
### Escuela Colombiana de Ingeniería
### Arquitecturas de Software - ARSW
## Ejercicio Introducción al paralelismo - Hilos - Caso BlackListSearch

## Integrantes: David Santiago Villadiego, Juan Esteban Lozano Cárdenas


### Dependencias:
####   Lecturas:
*  [Threads in Java](http://beginnersbook.com/2013/03/java-threads/)  (Hasta 'Ending Threads')
*  [Threads vs Processes]( http://cs-fundamentals.com/tech-interview/java/differences-between-thread-and-process-in-java.php)

### Descripción
Este ejercicio contiene una introducción a la programación con hilos en Java, además de su aplicación a un caso concreto.  

**Parte I - Introducción a Hilos en Java**

1. De acuerdo con lo revisado en las lecturas, complete las clases CountThread para que estas definan el ciclo de vida de un hilo que imprima por pantalla los números entre A y B.

	La clase CountThread se completó creando dos números enteros para realizar el ciclo entre los números A y B; luego, se creó el constructor y, por último, se implementó el ciclo for utilizando los números previamente brindados.
	![](img/primer_punto.png)

2. Complete el método __main__ de la clase CountMainThreads para que:
	1. Cree 3 hilos de tipo CountThread, asignándole al primero el intervalo [0..99], al segundo [99..199], y al tercero [200..299].

			Se crearon tres CountThread para que cada uno represente los intervalos requeridos, llamando a la clase CountThread.

	2. Inicie los tres hilos con 'start()'.

			Para el inicio de la ejecución con start(), se llaman los tres hilos utilizando el método start(), donde en la ejecución se observa que los resultados se establecen en un orden aleatorio, puesto que se ejecutan en paralelo y el orden no está garantizado.
		![](img/start.png)
	3. Ejecute y revise la salida por pantalla. 

			Para la ejecución con run(), se llaman los mismos tres hilos ya creados sin que se creen más hilos; en este caso, toda la ejecución se realiza en el hilo principal, es decir, en el main, donde un hilo se ejecuta después del otro, dándonos como resultado una ejecución secuencial.
		![](img/run.png)

	4. Cambie el incio con 'start()' por 'run()'. Cómo cambia la salida?, por qué?.


**Parte II - Ejercicio Black List Search**


Para un software de vigilancia automática de seguridad informática se está desarrollando un componente encargado de validar las direcciones IP en varios miles de listas negras (de host maliciosos) conocidas, y reportar aquellas que existan en al menos cinco de dichas listas. 

Dicho componente está diseñado de acuerdo con el siguiente diagrama, donde:

- HostBlackListsDataSourceFacade es una clase que ofrece una 'fachada' para realizar consultas en cualquiera de las N listas negras registradas (método 'isInBlacklistServer'), y que permite también hacer un reporte a una base de datos local de cuando una dirección IP se considera peligrosa. Esta clase NO ES MODIFICABLE, pero se sabe que es 'Thread-Safe'.

- HostBlackListsValidator es una clase que ofrece el método 'checkHost', el cual, a través de la clase 'HostBlackListDataSourceFacade', valida en cada una de las listas negras un host determinado. En dicho método está considerada la política de que al encontrarse un HOST en al menos cinco listas negras, el mismo será registrado como 'no confiable', o como 'confiable' en caso contrario. Adicionalmente, retornará la lista de los números de las 'listas negras' en donde se encontró registrado el HOST.

![](img/Model.png)

Al usarse el módulo, la evidencia de que se hizo el registro como 'confiable' o 'no confiable' se dá por lo mensajes de LOGs:

INFO: HOST 205.24.34.55 Reported as trustworthy

INFO: HOST 205.24.34.55 Reported as NOT trustworthy


Al programa de prueba provisto (Main), le toma sólo algunos segundos análizar y reportar la dirección provista (200.24.34.55), ya que la misma está registrada más de cinco veces en los primeros servidores, por lo que no requiere recorrerlos todos. Sin embargo, hacer la búsqueda en casos donde NO hay reportes, o donde los mismos están dispersos en las miles de listas negras, toma bastante tiempo.

Éste, como cualquier método de búsqueda, puede verse como un problema [vergonzosamente paralelo](https://en.wikipedia.org/wiki/Embarrassingly_parallel), ya que no existen dependencias entre una partición del problema y otra.

Para 'refactorizar' este código, y hacer que explote la capacidad multi-núcleo de la CPU del equipo, realice lo siguiente:

1. Cree una clase de tipo Thread que represente el ciclo de vida de un hilo que haga la búsqueda de un segmento del conjunto de servidores disponibles. Agregue a dicha clase un método que permita 'preguntarle' a las instancias del mismo (los hilos) cuantas ocurrencias de servidores maliciosos ha encontrado o encontró.

![](img/dos_punto_uno.png)

2. Agregue al método 'checkHost' un parámetro entero N, correspondiente al número de hilos entre los que se va a realizar la búsqueda (recuerde tener en cuenta si N es par o impar!). Modifique el código de este método para que divida el espacio de búsqueda entre las N partes indicadas, y paralelice la búsqueda a través de N hilos. Haga que dicha función espere hasta que los N hilos terminen de resolver su respectivo sub-problema, agregue las ocurrencias encontradas por cada hilo a la lista que retorna el método, y entonces calcule (sumando el total de ocurrencuas encontradas por cada hilo) si el número de ocurrencias es mayor o igual a _BLACK_LIST_ALARM_COUNT_. Si se da este caso, al final se DEBE reportar el host como confiable o no confiable, y mostrar el listado con los números de las listas negras respectivas. Para lograr este comportamiento de 'espera' revise el método [join](https://docs.oracle.com/javase/tutorial/essential/concurrency/join.html) del API de concurrencia de Java. Tenga también en cuenta:

	* Dentro del método checkHost Se debe mantener el LOG que informa, antes de retornar el resultado, el número de listas negras revisadas VS. el número de listas negras total (línea 60). Se debe garantizar que dicha información sea verídica bajo el nuevo esquema de procesamiento en paralelo planteado.

	* Se sabe que el HOST 202.24.34.55 está reportado en listas negras de una forma más dispersa, y que el host 212.24.24.55 NO está en ninguna lista negra.

	se reconstruye los metodos para que asi podamos lograr el analisis de los hilos quedando asi las clases :

	1. Host Black List:
![](img/hostuno.png)
![](img/hostdos.png) 
	2. Black List Search:
![](img/Blacklist.png)



**Parte II.I Para discutir la próxima clase (NO para implementar aún)**

La estrategia de paralelismo antes implementada es ineficiente en ciertos casos, pues la búsqueda se sigue realizando aún cuando los N hilos (en su conjunto) ya hayan encontrado el número mínimo de ocurrencias requeridas para reportar al servidor como malicioso. Cómo se podría modificar la implementación para minimizar el número de consultas en estos casos?, qué elemento nuevo traería esto al problema?

Respuesta: La implementación puede modificarse incorporando un mecanismo de terminación temprana que permita detener la ejecución de los hilos una vez que, de forma conjunta, se haya alcanzado el número mínimo de ocurrencias necesario para reportar al servidor como malicioso, para lograrlo, los hilos podrían compartir un contador global de ocurrencias y verificar periódicamente si dicho contador ya cumple la condición requerida; en ese momento, los hilos que aún estén en ejecución pueden interrumpirse o evitar realizar nuevas consultas, de esta manera, se reduce el número total de búsquedas y consultas innecesarias, mejorando la eficiencia del sistema y disminuyendo el consumo de recursos.

**Parte III - Evaluación de Desempeño**

A partir de lo anterior, implemente la siguiente secuencia de experimentos para realizar las validación de direcciones IP dispersas (por ejemplo 202.24.34.55), tomando los tiempos de ejecución de los mismos (asegúrese de hacerlos en la misma máquina):

1. Un solo hilo.
2. Tantos hilos como núcleos de procesamiento (haga que el programa determine esto haciendo uso del [API Runtime](https://docs.oracle.com/javase/7/docs/api/java/lang/Runtime.html)).
3. Tantos hilos como el doble de núcleos de procesamiento.
4. 50 hilos.
5. 100 hilos.

Al iniciar el programa ejecute el monitor jVisualVM, y a medida que corran las pruebas, revise y anote el consumo de CPU y de memoria en cada caso. ![](img/jvisualvm.png)

Con lo anterior, y con los tiempos de ejecución dados, haga una gráfica de tiempo de solución vs. número de hilos. Analice y plantee hipótesis con su compañero para las siguientes preguntas (puede tener en cuenta lo reportado por jVisualVM):

1. Here is the test code for the different amount of threads: 

![alt text](img/CodeTest.png)

2. Terminal output and jVisualVM:

![alt text](img/TerminalResult.png)
![alt text](img/VisualVM.png)

**Parte IV - Ejercicio Black List Search**

1. Según la [ley de Amdahls](https://www.pugetsystems.com/labs/articles/Estimating-CPU-Performance-using-Amdahls-Law-619/#WhatisAmdahlsLaw?):

	![](img/ahmdahls.png), donde _S(n)_ es el mejoramiento teórico del desempeño, _P_ la fracción paralelizable del algoritmo, y _n_ el número de hilos, a mayor _n_, mayor debería ser dicha mejora. Por qué el mejor desempeño no se logra con los 500 hilos?, cómo se compara este desempeño cuando se usan 200?. 

2. Cómo se comporta la solución usando tantos hilos de procesamiento como núcleos comparado con el resultado de usar el doble de éste?.

3. De acuerdo con lo anterior, si para este problema en lugar de 100 hilos en una sola CPU se pudiera usar 1 hilo en cada una de 100 máquinas hipotéticas, la ley de Amdahls se aplicaría mejor?. Si en lugar de esto se usaran c hilos en 100/c máquinas distribuidas (siendo c es el número de núcleos de dichas máquinas), se mejoraría?. Explique su respuesta.

Respuestas:
1. El mejor desempeño no se logra utilizando 500 hilos debido a que la ley de Amdahl representa un límite teórico que no considera los costos reales asociados a la ejecución concurrente. Al aumentar excesivamente el número de hilos, el sistema incurre en una sobrecarga significativa por la creación, gestión y planificación de los mismos, además de un incremento en los cambios de contexto cuando el número de hilos supera la cantidad de núcleos disponibles. Esto provoca que una parte considerable del tiempo de ejecución se invierta en tareas administrativas en lugar de cómputo útil, reduciendo el rendimiento global. En comparación, el uso de 200 hilos presenta un mejor balance entre paralelismo y sobrecarga, permitiendo un aprovechamiento más eficiente de los recursos del sistema y, en muchos casos, un desempeño igual o superior al obtenido con 500 hilos.
2. Cuando se emplea una cantidad de hilos igual al número de núcleos disponibles en la CPU, cada hilo puede ejecutarse en paralelo real sin necesidad de competir constantemente por el procesador, lo que permite maximizar el uso de la capacidad de cómputo. En cambio, al utilizar el doble de hilos que núcleos, no se obtiene mayor paralelismo efectivo, ya que los hilos adicionales deben alternarse en la ejecución, incrementando los cambios de contexto y la contención por recursos compartidos. Como resultado, el desempeño no mejora de manera significativa y puede incluso degradarse respecto al caso en el que el número de hilos coincide con el número de núcleos.
3. Si en lugar de ejecutar 100 hilos en una sola CPU se pudiera utilizar un hilo en cada una de 100 máquinas distintas, la ley de Amdahl se aplicaría de forma más favorable, ya que cada hilo dispondría de un procesador independiente y se reduciría la competencia por recursos locales. En este escenario, el paralelismo es más cercano al ideal asumido por el modelo teórico, aunque el desempeño final dependería del costo de comunicación y sincronización entre máquinas. Si el problema presenta una alta fracción paralelizable y una baja necesidad de intercambio de información, el mejoramiento obtenido sería mayor que en una sola máquina con múltiples hilos.
