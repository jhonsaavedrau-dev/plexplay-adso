<%-- Formulario de inicio de sesión (POST /login) --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Ingresar | Panel docente PLEX PLAY</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="acceso">
  <main class="tarjeta login">
    <div class="marca"><span class="logo">P</span> PLEX PLAY <small>Panel docente</small></div>
    <h1>Ingresar</h1>
    <c:if test="${not empty error}">
      <p class="aviso error" role="alert"><c:out value="${error}"/></p>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
      <label for="correo">Correo</label>
      <input id="correo" name="correo" type="email" required maxlength="100" autocomplete="username"
             value="<c:out value='${correo}'/>">
      <label for="clave">Contraseña</label>
      <input id="clave" name="clave" type="password" required autocomplete="current-password">
      <button type="submit" class="boton">Ingresar</button>
    </form>
    <p class="nota">Cuenta de demostración: docente@plexplay.demo · Docente2026</p>
  </main>
</body>
</html>
