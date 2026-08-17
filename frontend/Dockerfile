FROM python:3.12-alpine

WORKDIR /app

COPY run-frontend.sh ./

RUN chmod +x /app/run-frontend.sh

EXPOSE 4200

CMD ["/app/run-frontend.sh"]
