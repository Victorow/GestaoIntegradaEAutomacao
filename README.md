# Sistema de Gestão de Compras

Sistema completo de gestão de compras com backend Java Spring Boot, frontend web React e aplicativo mobile React Native com Expo.

## 📋 Sobre o Projeto

Sistema desenvolvido para gerenciar o processo completo de compras, incluindo:
- Requisições de compra
- Gestão de fornecedores
- Orçamentos
- Pedidos
- Produtos

## 🛠️ Tecnologias Utilizadas

### Backend
- **Java 17+**
- **Spring Boot**
- **Spring Data JPA**
- **SQLite** (Database)
- **Maven**

### Frontend Web
- **React 18**
- **Axios** (Cliente HTTP)
- **CSS3**

### Frontend Mobile
- **React Native 0.81.5**
- **Expo SDK 54**
- **React 19.1.0**
- **Axios** (Cliente HTTP)

## 🚀 Como Executar

### Backend

1. Navegue até o diretório do backend:
```bash
cd backend
```

2. Execute com Maven:
```bash
./mvnw spring-boot:run
```

O backend estará disponível em: `http://localhost:8080`

### Frontend Web

1. Navegue até o diretório do frontend web:
```bash
cd frontend-web
```

2. Instale as dependências:
```bash
npm install
```

3. Execute o projeto:
```bash
npm start
```

O frontend web estará disponível em: `http://localhost:3000`

### Frontend Mobile

1. Navegue até o diretório do frontend mobile:
```bash
cd frontend-mobile
```

2. Instale as dependências:
```bash
npm install
```

3. Execute o projeto:
```bash
npx expo start
```

4. Para executar no Android:
```bash
npx expo start --android
```

5. Para executar no iOS:
```bash
npx expo start --ios
```

## 📦 Estrutura do Projeto

```
SiteGESTAO/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/gestao/
│   │       │   ├── config/         # Configurações (CORS, etc)
│   │       │   ├── controller/     # Controllers REST
│   │       │   ├── model/          # Entidades
│   │       │   ├── repository/     # Repositórios JPA
│   │       │   └── service/        # Serviços de negócio
│   │       └── resources/
│   │           └── application.properties
│   ├── pom.xml
│   └── gestao_compras.db          # Banco de dados SQLite
│
├── frontend-web/
│   ├── public/
│   ├── src/
│   │   ├── App.js                 # Componente principal
│   │   ├── App.css
│   │   └── index.js
│   └── package.json
│
└── frontend-mobile/
    ├── App.js                     # Componente principal mobile
    ├── app.json                   # Configuração Expo
    ├── babel.config.js
    └── package.json
```

## 🔧 Endpoints da API

### Requisições de Compra
- `GET /api/requisicoes` - Lista todas as requisições
- `POST /api/requisicoes` - Cria nova requisição
- `PUT /api/requisicoes/{id}` - Atualiza requisição
- `DELETE /api/requisicoes/{id}` - Remove requisição

### Fornecedores
- `GET /api/fornecedores` - Lista todos os fornecedores
- `POST /api/fornecedores` - Cria novo fornecedor
- `PUT /api/fornecedores/{id}` - Atualiza fornecedor
- `DELETE /api/fornecedores/{id}` - Remove fornecedor

### Orçamentos
- `GET /api/orcamentos` - Lista todos os orçamentos
- `POST /api/orcamentos` - Cria novo orçamento
- `PUT /api/orcamentos/{id}` - Atualiza orçamento
- `DELETE /api/orcamentos/{id}` - Remove orçamento

### Pedidos
- `GET /api/pedidos` - Lista todos os pedidos
- `POST /api/pedidos` - Cria novo pedido
- `PUT /api/pedidos/{id}` - Atualiza pedido
- `DELETE /api/pedidos/{id}` - Remove pedido

### Produtos
- `GET /api/produtos` - Lista todos os produtos
- `POST /api/produtos` - Cria novo produto
- `PUT /api/produtos/{id}` - Atualiza produto
- `DELETE /api/produtos/{id}` - Remove produto

## 🔄 Atualizações Recentes

### Versão 2.0 - Atualização Expo SDK 54
- ✅ Atualizado Expo de SDK 52 para SDK 54
- ✅ Atualizado React para 19.1.0
- ✅ Atualizado React Native para 0.81.5
- ✅ Adicionado `expo-asset` (~12.0.9)
- ✅ Adicionado `babel-preset-expo` (~54.0.0)
- ✅ Corrigidos todos os erros de dependências

## 📝 Requisitos

### Backend
- Java 17 ou superior
- Maven 3.6 ou superior

### Frontend Web e Mobile
- Node.js 18 ou superior
- npm ou yarn

### Mobile (Adicional)
- Expo Go (para testar no dispositivo)
- Android Studio (para emulador Android)
- Xcode (para emulador iOS - apenas macOS)

## 🤝 Contribuindo

1. Faça um fork do projeto
2. Crie uma branch para sua feature (`git checkout -b feature/MinhaFeature`)
3. Commit suas mudanças (`git commit -m 'Adiciona MinhaFeature'`)
4. Push para a branch (`git push origin feature/MinhaFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT.

## 👤 Autor

Victor

## 📞 Suporte

Para suporte, entre em contato através do repositório do projeto.

---

⭐ Desenvolvido com Java, React e React Native

