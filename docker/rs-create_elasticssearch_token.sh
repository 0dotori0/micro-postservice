docker exec -it elasticsearch /bin/bash << EOF
elasticsearch-service-tokens create elastic/kibana kibana_token
EOF