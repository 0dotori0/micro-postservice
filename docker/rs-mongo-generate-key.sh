##Key File 폴더 권한 생성 - 먼저 실행
sudo rm -rf ./keyfile-data
mkdir -p ./keyfile-data
openssl rand -base64 756 > ./keyfile-data/mongo-keyfile
chmod 400 ./keyfile-data/mongo-keyfile
