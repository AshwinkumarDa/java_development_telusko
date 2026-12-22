# kafka-producer

```
copy kafka/config/server.properties file and update below values if applicable - 
    node.id=2
    controller.quorum.bootstrap.servers=localhost:9093
    listeners=PLAINTEXT://:9094,CONTROLLER://:9095
    advertised.listeners=PLAINTEXT://localhost:9094,CONTROLLER://localhost:9095
    log.dirs=/tmp/kraft-combined-logs-2


bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 describe --status       
bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 describe --status       
bin/kafka-topics.sh --create --topic telusko --bootstrap-server localhost:9092 --partitions 4 --replication-factor 2

bin/kafka-topics.sh --describe --topic telusko --bootstrap-server localhost:9092
bin/kafka-topics.sh --list --bootstrap-server localhost:9092   

Last login: Tue Dec 22 14:20:50 on ttys001
ashwinkumard@ashwinkumards-Mac-mini ~ % bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 describe --status

zsh: no such file or directory: bin/kafka-metadata-quorum.sh
ashwinkumard@ashwinkumards-Mac-mini ~ % cd kafka_2.13-4.4.0 
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 describe --status

ClusterId:              Lnge992QQMmq1PrWF15asg
LeaderId:               1
LeaderEpoch:            1
HighWatermark:          2022
MaxFollowerLag:         0
MaxFollowerLagTimeMs:   0
CurrentVoters:          [{"id": 1, "directoryId": "9aKL9ZzrSC2S2R_6Y2DHrg", "endpoints": ["CONTROLLER://localhost:9093"]}]
CurrentObservers:       [{"id": 2, "directoryId": "HGV8notdhLWJ6_dHsF81RQ"}]
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % bin/kafka-topics.sh --create --topic telusko --bootstrap-server localhost:9092 --partitions 4 --replication-factor 2

Created topic telusko.
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % bin/kafka-topics.sh --describe --topic telusko --bootstrap-server localhost:9092

Topic: telusko	TopicId: 3p3wtdn0QAW8JETEwJ5_vg	PartitionCount: 4	ReplicationFactor: 2	Configs: min.insync.replicas=1,segment.bytes=1073741824
	Topic: telusko	Partition: 0	Leader: 2	Replicas: 2,1	Isr: 2,Elr: 	LastKnownElr: 
	Topic: telusko	Partition: 1	Leader: 1	Replicas: 1,2	Isr: 1,Elr: 	LastKnownElr: 
	Topic: telusko	Partition: 2	Leader: 1	Replicas: 1,2	Isr: 1,Elr: 	LastKnownElr: 
	Topic: telusko	Partition: 3	Leader: 2	Replicas: 2,1	Isr: 2,Elr: 	LastKnownElr: 
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % 
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % bin/kafka-topics.sh --list --bootstrap-server localhost:9092 

telusko
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % 
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % 
ashwinkumard@ashwinkumards-Mac-mini kafka_2.13-4.4.0 % bin/kafka-metadata-quorum.sh --bootstrap-server localhost:9092 describe --status                                    



```