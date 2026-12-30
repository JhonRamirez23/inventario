# Manual de usuario — Inventario y nómina

## 1. Para qué sirve
Esta aplicación permite, desde un mismo lugar:

- consultar y mantener los productos del inventario,
- registrar las compras recibidas y actualizar las existencias,
- registrar empleados y liquidar la nómina de un periodo,
- crear accesos para las personas de compras y nómina.

## 2. Cómo iniciar la aplicación
- Debes crear una variable de entorno .env en la raíz del proyecto con los datos de ejemplo escritos en .env.example.
 La contraseña debe ser una propia y el puerto debe ser distinto a 5432 (instalación por defecto de PostgreSQL local)
 Se recomienda, en caso de tener PostgreSQL local y para hacer uso del contenedor, poner 55432 como puerto en .env
- La persona que instala el sistema debe tener Docker, Java 21, Node.js y Bash (en
 Windows, Git Bash). Desde la carpeta del proyecto ejecuta:
 ```bash
   bash start.sh
 ```

Cuando termine de iniciar, abre en el navegador **http://localhost:4200**.
Mientras uses la aplicación, no cierres la ventana donde ejecutaste el comando.

## 3. Usuarios de prueba

| Usuario | Contraseña | Para qué se usa |
|---|---|---|
| superadmin | Demo2026* | Administra todo, incluidos los usuarios |
| compras | Demo2026* | Productos y compras |
| nomina | Demo2026* | Empleados y nómina |

Estas claves son solo para la demostración. Si quien instaló el sistema las cambió,
pídele las nuevas.

## 4. Iniciar y cerrar sesión

![Pantalla de inicio de sesión](docs/capturas/01-login.png)

1. Escribe el nombre del usuario en **Usuario**.
2. Escribe la clave en **Contraseña**.
3. Pulsa **Ingresar**.

Si el usuario o la contraseña no son correctos, verás el mensaje
**Usuario o contraseña inválidos**:

![Error al iniciar sesión](docs/capturas/01-login-inavlido.png)

Para salir, pulsa **Salir** en la esquina superior derecha. Allí también ves con qué
usuario y rol entraste.

### Qué ve cada rol en el menú

| Rol | Opciones del menú |
|---|---|
| Superadmin | Productos, Nueva compra, Empleados y nómina, Usuarios |
| Compras | Productos, Nueva compra |
| Nómina | Empleados y nómina |

**Usuario de compras:**

![Menú del usuario de compras](docs/capturas/07-perfil-compra.png)

**Usuario de nómina:**

![Menú del usuario de nómina](docs/capturas/08-perfil-nomina.png)

## 5. Productos

![Lista de productos](docs/capturas/02-productos.png)

En **Productos** ves el nombre, la categoría, el código (SKU), el precio unitario y
las existencias de cada producto.

- Para ver una sola categoría, elígela en la lista **Todas las categorías**.
- Para volver a cargar los datos, pulsa **Actualizar lista**.
- Para cambiar un producto, pulsa **Editar** en su fila, modifica los datos y guarda.

### Crear un producto

![Formulario de nuevo producto](docs/capturas/03-nuevo-producto.png)

1. En **Productos**, pulsa **Nuevo producto**.
2. Escribe el **Nombre** y el **SKU** (un código para identificar el producto).
3. Elige la **Categoría**.
4. Escribe el **Precio unitario**, sin puntos ni símbolo de pesos.
5. Si quieres, escribe una **Descripción**.
6. Pulsa **Crear producto**. Para salir sin crear, pulsa **Cancelar**.

## 6. Registrar una compra

![Registro de una compra](docs/capturas/04-compra.png)

Usa esta opción cuando recibas mercancía.

1. Entra en **Nueva compra**.
2. Elige el **Producto** recibido.
3. Escribe la **Cantidad** y el **Precio unitario**.
4. Si recibiste más productos, pulsa **Agregar producto** y repite los pasos 2 y 3.
   Puedes quitar una línea con la **×**.
5. Revisa el **Resumen**: productos, unidades recibidas y total estimado.
6. Pulsa **Registrar compra**.

**Resultado:** las existencias de esos productos aumentan y queda guardado el
movimiento. Puedes comprobarlo en **Productos**.

## 7. Empleados y nómina

![Empleados y liquidación](docs/capturas/05-liquidacion.png)

En **Empleados y nómina** ves el equipo registrado, con su documento, salario base y
estado. Para registrar a alguien, pulsa **Agregar empleado** y completa sus datos.

### Liquidar un periodo

1. Elige el **Inicio del periodo** y el **Fin del periodo**.
2. Pulsa **Calcular y guardar liquidación** (el botón se ve apagado mientras faltan
   las fechas).
3. Aparece el mensaje **Liquidación calculada y guardada**.
4. Debajo verás el periodo, el estado **CLOSED** (cerrada), el total neto y el
   detalle por empleado.

**Importante:** cada liquidación toma el salario base completo de cada empleado, sin
importar cuántos días tenga el periodo. Las deducciones son cero. No calcula
prestaciones ni otras reglas de la ley colombiana.

### Si las fechas están al revés
La fecha final no puede ser anterior a la inicial. En ese caso verás este mensaje;
corrige las fechas y vuelve a pulsar el botón.

![Error en las fechas de la liquidación](docs/capturas/09-error-fechas-liquidacion.png)

## 8. Crear usuarios (solo superadmin)

![Alta de usuarios](docs/capturas/06-usuarios.png)

1. Entra en **Usuarios**.
2. Escribe el **Nombre de usuario**.
3. Escribe la **Contraseña inicial**, de 8 a 72 caracteres.
4. Elige el **Rol**: Compras o Nómina.
5. Pulsa **Crear usuario**.

## 9. Errores comunes y qué hacer

| Qué ocurre | Qué hacer |
|---|---|
| La página no abre | Comprueba que la ventana de `bash start.sh` siga abierta y que Docker esté encendido |
| Contraseña de PostgreSQL incorrecta | Revisa que hayas creado la variable de entorno a partir del ejemplo .env.example |
| «Usuario o contraseña inválidos» | Revisa ambos datos, incluidas mayúsculas y símbolos |
| «El periodo final debe ser igual o posterior al periodo inicial» | Elige una fecha final igual o posterior a la inicial |
| No ves una opción del menú | Tu rol no tiene acceso; pide ayuda al superadmin |
| «Ingresa un nombre de usuario.» | Completa el campo **Nombre de usuario** |
| «Usa entre 8 y 72 caracteres.» | Cambia la longitud de la contraseña |

## 10. Lo que la aplicación no hace
- No calcula prestaciones, prorrateos ni reglas legales de nómina.