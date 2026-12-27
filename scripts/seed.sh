#!/usr/bin/env bash
# Carga datos de ejemplo en JobTrack API. La aplicación debe estar en marcha
# y las tablas vacías, para que los ids empiecen en 1.
URL="${URL:-http://localhost:8080/api}"

post() {
  curl -s -o /dev/null -w "%{http_code} " -X POST "$URL/$1" \
    -H "Content-Type: application/json" -d "$2"
}

echo "Empresas (ids 1-4):"
post empresas '{"nombre":"Acme","ciudad":"Barcelona"}'
post empresas '{"nombre":"Nube Norte","ciudad":"Madrid"}'
post empresas '{"nombre":"DataLab","ciudad":"Valencia"}'
post empresas '{"nombre":"Fintech Sur","ciudad":"Sevilla"}'
echo

echo "Tecnologías (ids 1-8):"
for t in Java "Spring Boot" MySQL AWS Docker Python React Git; do
  post tecnologias "{\"nombre\":\"$t\"}"
done
echo

echo "Ofertas:"
post ofertas '{"titulo":"Backend Java junior","salarioMin":20000,"salarioMax":26000,"fechaPublicacion":"2026-12-01","estado":"APLICADA","empresaId":1,"tecnologiaIds":[1,2,3,8]}'
post ofertas '{"titulo":"Desarrollador Java Spring","salarioMin":24000,"salarioMax":30000,"fechaPublicacion":"2026-12-03","estado":"ENTREVISTA","empresaId":2,"tecnologiaIds":[1,2,4,5]}'
post ofertas '{"titulo":"Ingeniero de datos junior","salarioMin":22000,"salarioMax":28000,"fechaPublicacion":"2026-12-05","estado":"GUARDADA","empresaId":3,"tecnologiaIds":[6,3,4]}'
post ofertas '{"titulo":"Cloud Engineer junior","salarioMin":26000,"salarioMax":32000,"fechaPublicacion":"2026-12-08","estado":"APLICADA","empresaId":2,"tecnologiaIds":[4,5,8]}'
post ofertas '{"titulo":"Backend Java","salarioMin":28000,"salarioMax":34000,"fechaPublicacion":"2026-12-10","estado":"RECHAZADA","empresaId":4,"tecnologiaIds":[1,2,3,5]}'
post ofertas '{"titulo":"Full stack React y Java","salarioMin":21000,"salarioMax":27000,"fechaPublicacion":"2026-12-12","estado":"GUARDADA","empresaId":1,"tecnologiaIds":[1,7,3]}'
post ofertas '{"titulo":"Analista de datos","salarioMin":20000,"salarioMax":25000,"fechaPublicacion":"2026-12-14","estado":"APLICADA","empresaId":3,"tecnologiaIds":[6,3]}'
post ofertas '{"titulo":"Prácticas backend Java","fechaPublicacion":"2026-12-15","estado":"GUARDADA","empresaId":4,"tecnologiaIds":[1,2,8]}'
post ofertas '{"titulo":"DevOps junior","salarioMin":25000,"salarioMax":31000,"fechaPublicacion":"2026-12-16","estado":"ENTREVISTA","empresaId":2,"tecnologiaIds":[5,4,8]}'
post ofertas '{"titulo":"Backend Python FastAPI","salarioMin":23000,"salarioMax":29000,"fechaPublicacion":"2026-12-18","estado":"GUARDADA","empresaId":3,"tecnologiaIds":[6,5,3]}'
post ofertas '{"titulo":"Java developer","salarioMin":22000,"salarioMax":28000,"fechaPublicacion":"2026-12-19","estado":"ACEPTADA","empresaId":1,"tecnologiaIds":[1,2,3]}'
post ofertas '{"titulo":"Cloud Practitioner trainee","salarioMin":18000,"salarioMax":22000,"fechaPublicacion":"2026-12-20","estado":"RECHAZADA","empresaId":3,"tecnologiaIds":[4,8]}'
echo
