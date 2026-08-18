FROM node:20-alpine
WORKDIR /app
COPY package.json ./
RUN npm install
COPY . .
EXPOSE 8082 19000 19001 19002
CMD ["npm", "start"]
