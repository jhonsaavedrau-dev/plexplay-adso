<%-- Formulario para registrar o editar un estudiante (POST /estudiantes) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="esNuevo" value="${estudiante.idEstudiante == 0}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${esNuevo ? 'Registrar' : 'Editar'} estudiante | Panel docente PLEX PLAY</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<%@ include file="encabezado.jspf" %>
<main class="contenido estrecho">
  <h1>${esNuevo ? 'Registrar estudiante' : 'Editar estudiante'}</h1>
  <c:if test="${not empty error}">
    <p class="aviso error" role="alert"><c:out value="${error}"/></p>
  </c:if>
  <form method="post" action="${pageContext.request.contextPath}/estudiantes" class="tarjeta formulario">
    <input type="hidden" name="csrf" value="${sessionScope.tokenCsrf}">
    <input type="hidden" name="accion" value="guardar">
    <input type="hidden" name="idEstudiante" value="${esNuevo ? '' : estudiante.idEstudiante}">

    <label for="nombreCompleto">Nombre completo</label>
    <input id="nombreCompleto" name="nombreCompleto" required minlength="3" maxlength="80"
           value="<c:out value='${estudiante.nombreCompleto}'/>">

    <label for="correo">Correo</label>
    <input id="correo" name="correo" type="email" required maxlength="100" value="<c:out value='${estudiante.correo}'/>">

    <div class="dos">
      <div>
        <label for="idGrupo">Grupo</label>
        <select id="idGrupo" name="idGrupo">
          <c:forEach var="g" items="${grupos}">
            <option value="${g.idGrupo}" ${g.idGrupo == estudiante.idGrupo ? 'selected' : ''}><c:out value="${g.nombre}"/></option>
          </c:forEach>
        </select>
      </div>
      <div>
        <label for="fechaNacimiento">Fecha de nacimiento</label>
        <input id="fechaNacimiento" name="fechaNacimiento" type="date" required value="${estudiante.fechaNacimiento}">
      </div>
    </div>
    <div class="dos">
      <div>
        <label for="xpTotal">XP</label>
        <input id="xpTotal" name="xpTotal" type="number" min="0" max="1000000" required value="${estudiante.xpTotal}">
      </div>
      <div>
        <label for="rachaDias">Racha (días)</label>
        <input id="rachaDias" name="rachaDias" type="number" min="0" max="3650" required value="${estudiante.rachaDias}">
      </div>
    </div>
    <div class="fila">
      <button type="submit" class="boton">Guardar</button>
      <a class="boton secundario" href="${pageContext.request.contextPath}/estudiantes">Cancelar</a>
    </div>
  </form>
</main>
</body>
</html>
