docker exec -i mongo1 mongosh -u admin -p admin1234! << EOF
rs.reconfig({
  _id : "rs0",
  members: [
    {_id : 0, host : "mongo1:27017", priority: 2 },
    {_id : 1, host : "mongo2:27017", priority: 1 },
    {_id : 2, host : "mongo3:27017", priority: 0.5 }
  ]
},{force: true})
EOF