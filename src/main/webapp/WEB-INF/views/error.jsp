<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<jsp:include page="header.jsp"/>
<div class="card narrow">
  <h1>Oops</h1>
  <p>Something went wrong, or you cannot open that page.</p>
  <a class="btn" href="${pageContext.request.contextPath}/">Go home</a>
</div>
<jsp:include page="footer.jsp"/>
