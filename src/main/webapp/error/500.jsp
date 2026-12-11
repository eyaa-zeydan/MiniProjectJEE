<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Erreur du serveur (500)</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <style>
    .err-wrap { margin: auto; width: 100%; max-width: 480px; padding: 24px; }
    .err-card { text-align: center; padding: 44px 32px; }
    .err-code { font-size: 84px; font-weight: 800; letter-spacing: -.04em; line-height: 1; color: var(--danger); margin: 0 0 10px; }
    .err-card h1 { margin: 0 0 8px; font-size: 22px; font-weight: 800; }
    .err-card p { margin: 0 0 26px; color: var(--muted); font-size: 14px; line-height: 1.6; }
    .err-actions { display: flex; gap: 10px; justify-content: center; flex-wrap: wrap; }
  </style>
</head>
<body>
  <main class="err-wrap">
    <div class="panel err-card">
      <div class="err-code">500</div>
      <h1>Une erreur est survenue</h1>
      <p>Le serveur a rencontré un problème en traitant votre demande. Réessayez dans un instant ; si l'erreur persiste, contactez l'administrateur.</p>
      <div class="err-actions">
        <a class="btn" href="${pageContext.request.contextPath}/">Retour à l'accueil</a>
        <a class="btn btn-light" href="javascript:location.reload()">Réessayer</a>
      </div>
    </div>
  </main>
</body>
</html>