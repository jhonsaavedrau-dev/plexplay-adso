<%-- Lista de estudiantes: filtros por GET y eliminación por POST --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalDate, java.time.format.DateTimeFormatter, java.util.Locale" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%!
    // Declaración JSP: formato de la fecha que se muestra en el pie
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "CO"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Estudiantes | Panel docente PLEX PLAY</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<%@ include file="encabezado.jspf" %>
<main class="contenido">
  <div class="fila">
    <h1>Estudiantes</h1>
    <a class="boton" href="?accion=nuevo">+ Registrar estudiante</a>
  </div>

  <c:if test="${not empty aviso}">
    <p class="aviso ${tipoAviso}" role="status"><c:out value="${aviso}"/></p>
  </c:if>

  <%-- Filtros: formulario GET, los parámetros quedan en la URL --%>
  <form method="get" class="filtros">
    <label for="grupo">Grupo</label>
    <select id="grupo" name="grupo">
      <option value="">Todos</option>
      <c:forEach var="g" items="${grupos}">
        <option value="${g.idGrupo}" ${g.idGrupo == grupoSeleccionado ? 'selected' : ''}><c:out value="${g.nombre}"/></option>
      </c:forEach>
    </select>
    <label for="q">Buscar</label>
    <input id="q" name="q" type="search" maxlength="60" placeholder="Nombre o correo" value="<c:out value='${busqueda}'/>">
    <button type="submit" class="boton secundario">Filtrar</button>
  </form>

  <table>
    <thead><tr><th>Id</th><th>Nombre</th><th>Correo</th><th>Grupo</th><th>Nacimiento</th><th>XP</th><th>Racha</th><th>Acciones</th></tr></thead>
    <tbody>
      <c:forEach var="e" items="${estudiantes}">
        <tr>
          <td>${e.idEstudiante}</td>
          <td><c:out value="${e.nombreCompleto}"/></td>
          <td><c:out value="${e.correo}"/></td>
          <td>${e.idGrupo}</td>
          <td>${e.fechaNacimiento}</td>
          <td>${e.xpTotal}</td>
          <td>${e.rachaDias} días</td>
          <td class="acciones">
            <a href="?accion=editar&amp;id=${e.idEstudiante}">Editar</a>
            <form method="post" onsubmit="return confirm('¿Eliminar a este estudiante?');">
              <input type="hidden" name="csrf" value="${sessionScope.tokenCsrf}">
              <input type="hidden" name="accion" value="eliminar">
              <input type="hidden" name="id" value="${e.idEstudiante}">
              <button type="submit" class="enlace peligro">Eliminar</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty estudiantes}">
        <tr><td colspan="8">No hay estudiantes con ese filtro.</td></tr>
      </c:if>
    </tbody>
  </table>
  <p class="nota">${estudiantes.size()} estudiante(s) · Consultado el <%= LocalDate.now().format(FORMATO) %></p>
</main>
</body>
</html>
