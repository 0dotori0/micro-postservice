#kafka-cluster-id 생성
#docker run --rm bitnami/kafka:3.6.0 kafka-storage.sh random-uuid

#옵션	설명
#--broker-list	Kafka 브로커 주소 (host:port)
#--topic	메시지를 보낼 Kafka 토픽 이름
#docker exec -it kafka1 kafka-console-producer.sh --bootstrap-server localhost:19092 --topic message-topic
#안받은 메세지
#docker exec -it kafka1 kafka-console-consumer.sh --bootstrap-server localhost:19092 --topic message-topic
#처음부터 모든 메세지
#docker exec -it kafka1 kafka-console-consumer.sh --bootstrap-server localhost:19092 --topic message-topic --from-beginning
#오프셋 확인
#docker exec -it kafka1 kafka-consumer-groups.sh --bootstrap-server localhost:19092 --describe --group test-group