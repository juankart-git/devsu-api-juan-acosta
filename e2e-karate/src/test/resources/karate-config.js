function fn() {
  var clientesUrl = karate.properties['clientesBaseUrl'] || java.lang.System.getenv('CLIENTES_BASE_URL') || 'http://localhost:8081';
  var cuentasUrl = karate.properties['cuentasBaseUrl'] || java.lang.System.getenv('CUENTAS_BASE_URL') || 'http://localhost:8082';

  karate.configure('connectTimeout', 5000);
  karate.configure('readTimeout', 10000);
  return { clientesBaseUrl: clientesUrl, cuentasBaseUrl: cuentasUrl };
}
