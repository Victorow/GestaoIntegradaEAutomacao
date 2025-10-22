import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

const API_URL = 'http://localhost:8080/api';

function App() {
  const [activeTab, setActiveTab] = useState('home');
  const [apiStatus, setApiStatus] = useState(null);
  const [fornecedores, setFornecedores] = useState([]);
  const [produtos, setProdutos] = useState([]);
  const [requisicoes, setRequisicoes] = useState([]);
  const [estatisticas, setEstatisticas] = useState({});
  const [cepConsulta, setCepConsulta] = useState('');
  const [dadosCep, setDadosCep] = useState(null);
  const [loading, setLoading] = useState(false);
  
  // Formulários
  const [novoFornecedor, setNovoFornecedor] = useState({
    nome: '',
    cnpj: '',
    email: '',
    telefone: '',
    categoria: 'Materiais'
  });
  
  const [novoProduto, setNovoProduto] = useState({
    nome: '',
    descricao: '',
    codigo: '',
    precoReferencia: '',
    categoria: 'Materiais'
  });
  
  const [novaRequisicao, setNovaRequisicao] = useState({
    solicitante: '',
    departamento: '',
    quantidade: '',
    justificativa: '',
    prioridade: 'MEDIA'
  });

  useEffect(() => {
    checkApiStatus();
    carregarEstatisticas();
  }, []);

  const checkApiStatus = async () => {
    try {
      const response = await axios.get(`${API_URL}`);
      setApiStatus(response.data);
    } catch (error) {
      console.error('Erro ao verificar status da API:', error);
      setApiStatus({ status: 'offline', message: 'Erro ao conectar com a API' });
    }
  };

  const carregarEstatisticas = async () => {
    try {
      const [fornecedoresStats, produtosStats, requisicoesStats] = await Promise.all([
        axios.get(`${API_URL}/fornecedores/estatisticas`),
        axios.get(`${API_URL}/produtos/estatisticas`),
        axios.get(`${API_URL}/requisicoes/estatisticas`)
      ]);
      
      setEstatisticas({
        fornecedores: fornecedoresStats.data,
        produtos: produtosStats.data,
        requisicoes: requisicoesStats.data
      });
    } catch (error) {
      console.error('Erro ao carregar estatísticas:', error);
    }
  };

  const carregarFornecedores = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_URL}/fornecedores`);
      setFornecedores(response.data);
    } catch (error) {
      alert('Erro ao carregar fornecedores');
    }
    setLoading(false);
  };

  const carregarProdutos = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_URL}/produtos`);
      setProdutos(response.data);
    } catch (error) {
      alert('Erro ao carregar produtos');
    }
    setLoading(false);
  };

  const carregarRequisicoes = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_URL}/requisicoes`);
      setRequisicoes(response.data);
    } catch (error) {
      alert('Erro ao carregar requisições');
    }
    setLoading(false);
  };

  const criarFornecedor = async (e) => {
    e.preventDefault();
    try {
      await axios.post(`${API_URL}/fornecedores`, novoFornecedor);
      alert('Fornecedor cadastrado com sucesso!');
      setNovoFornecedor({ nome: '', cnpj: '', email: '', telefone: '', categoria: 'Materiais' });
      carregarFornecedores();
      carregarEstatisticas();
    } catch (error) {
      alert('Erro ao cadastrar fornecedor: ' + error.message);
    }
  };

  const criarProduto = async (e) => {
    e.preventDefault();
    try {
      await axios.post(`${API_URL}/produtos`, {
        ...novoProduto,
        precoReferencia: parseFloat(novoProduto.precoReferencia)
      });
      alert('Produto cadastrado com sucesso!');
      setNovoProduto({ nome: '', descricao: '', codigo: '', precoReferencia: '', categoria: 'Materiais' });
      carregarProdutos();
      carregarEstatisticas();
    } catch (error) {
      alert('Erro ao cadastrar produto: ' + error.message);
    }
  };

  const criarRequisicao = async (e) => {
    e.preventDefault();
    try {
      await axios.post(`${API_URL}/requisicoes`, {
        ...novaRequisicao,
        quantidade: parseInt(novaRequisicao.quantidade)
      });
      alert('Requisição criada com sucesso!');
      setNovaRequisicao({ solicitante: '', departamento: '', quantidade: '', justificativa: '', prioridade: 'MEDIA' });
      carregarRequisicoes();
      carregarEstatisticas();
    } catch (error) {
      alert('Erro ao criar requisição: ' + error.message);
    }
  };

  const consultarCep = async () => {
    if (!cepConsulta || cepConsulta.length !== 8) {
      alert('Digite um CEP válido (8 dígitos)');
      return;
    }
    
    setLoading(true);
    try {
      const response = await axios.get(`${API_URL}/externa/cep/${cepConsulta}`);
      setDadosCep(response.data);
      alert('CEP consultado com sucesso!');
    } catch (error) {
      alert('Erro ao consultar CEP: ' + error.message);
      setDadosCep(null);
    }
    setLoading(false);
  };

  const deletarFornecedor = async (id) => {
    if (window.confirm('Deseja realmente deletar este fornecedor?')) {
      try {
        await axios.delete(`${API_URL}/fornecedores/${id}`);
        alert('Fornecedor deletado com sucesso!');
        carregarFornecedores();
        carregarEstatisticas();
      } catch (error) {
        alert('Erro ao deletar fornecedor');
      }
    }
  };

  useEffect(() => {
    if (activeTab === 'fornecedores') carregarFornecedores();
    if (activeTab === 'produtos') carregarProdutos();
    if (activeTab === 'requisicoes') carregarRequisicoes();
  }, [activeTab]);

  return (
    <div className="App">
      <header className="App-header">
        <h1>🏢 Sistema de Gestão de Compras - WEB</h1>
        <p className="platform-badge">Plataforma: Web Desktop</p>
      </header>

      <div className="container">
        <nav className="tabs">
          <button className={activeTab === 'home' ? 'active' : ''} onClick={() => setActiveTab('home')}>
            🏠 Início
          </button>
          <button className={activeTab === 'fornecedores' ? 'active' : ''} onClick={() => setActiveTab('fornecedores')}>
            👥 Fornecedores
          </button>
          <button className={activeTab === 'produtos' ? 'active' : ''} onClick={() => setActiveTab('produtos')}>
            📦 Produtos
          </button>
          <button className={activeTab === 'requisicoes' ? 'active' : ''} onClick={() => setActiveTab('requisicoes')}>
            📋 Requisições
          </button>
          <button className={activeTab === 'api-externa' ? 'active' : ''} onClick={() => setActiveTab('api-externa')}>
            🌐 API Externa
          </button>
        </nav>

        <div className="content">
          {activeTab === 'home' && (
            <div className="home-content">
              <div className="status-card">
                <h2>Status da API</h2>
                {apiStatus ? (
                  <>
                    <div className={`status-indicator ${apiStatus.status}`}>
                      {apiStatus.status === 'online' ? '✅ Online' : '❌ Offline'}
                    </div>
                    <p><strong>Versão:</strong> {apiStatus.version}</p>
                    <p><strong>Banco de Dados:</strong> {apiStatus.database?.type} - {apiStatus.database?.status}</p>
                    <p><strong>Arquivo DB:</strong> {apiStatus.database?.file}</p>
                  </>
                ) : (
                  <p>Carregando...</p>
                )}
              </div>

              <div className="stats-grid">
                <div className="stat-card">
                  <h3>👥 Fornecedores</h3>
                  <p className="stat-number">{estatisticas.fornecedores?.total || 0}</p>
                  <p className="stat-detail">Ativos: {estatisticas.fornecedores?.ativos || 0}</p>
                </div>
                
                <div className="stat-card">
                  <h3>📦 Produtos</h3>
                  <p className="stat-number">{estatisticas.produtos?.total || 0}</p>
                  <p className="stat-detail">Estoque baixo: {estatisticas.produtos?.estoque_baixo || 0}</p>
                </div>
                
                <div className="stat-card">
                  <h3>📋 Requisições</h3>
                  <p className="stat-number">{estatisticas.requisicoes?.total || 0}</p>
                  <p className="stat-detail">Pendentes: {estatisticas.requisicoes?.pendentes || 0}</p>
                </div>
              </div>

              <div className="api-info">
                <h2>Endpoints Disponíveis</h2>
                <ul>
                  <li><code>GET /api/fornecedores</code> - Listar fornecedores</li>
                  <li><code>POST /api/fornecedores</code> - Criar fornecedor</li>
                  <li><code>GET /api/produtos</code> - Listar produtos</li>
                  <li><code>POST /api/produtos</code> - Criar produto</li>
                  <li><code>GET /api/requisicoes</code> - Listar requisições</li>
                  <li><code>POST /api/requisicoes</code> - Criar requisição</li>
                  <li><code>GET /api/externa/cep/:cep</code> - Consultar CEP (API externa)</li>
                </ul>
              </div>
            </div>
          )}

          {activeTab === 'fornecedores' && (
            <div className="section">
              <h2>Cadastro de Fornecedores</h2>
              <form onSubmit={criarFornecedor} className="form">
                <input type="text" placeholder="Nome *" value={novoFornecedor.nome} 
                  onChange={(e) => setNovoFornecedor({...novoFornecedor, nome: e.target.value})} required />
                <input type="text" placeholder="CNPJ *" value={novoFornecedor.cnpj} 
                  onChange={(e) => setNovoFornecedor({...novoFornecedor, cnpj: e.target.value})} required />
                <input type="email" placeholder="Email" value={novoFornecedor.email} 
                  onChange={(e) => setNovoFornecedor({...novoFornecedor, email: e.target.value})} />
                <input type="text" placeholder="Telefone" value={novoFornecedor.telefone} 
                  onChange={(e) => setNovoFornecedor({...novoFornecedor, telefone: e.target.value})} />
                <select value={novoFornecedor.categoria} 
                  onChange={(e) => setNovoFornecedor({...novoFornecedor, categoria: e.target.value})}>
                  <option value="Materiais">Materiais</option>
                  <option value="Serviços">Serviços</option>
                  <option value="Tecnologia">Tecnologia</option>
                  <option value="Alimentos">Alimentos</option>
                </select>
                <button type="submit" className="btn-primary">Cadastrar Fornecedor</button>
              </form>

              <h3>Lista de Fornecedores ({fornecedores.length})</h3>
              {loading ? <p>Carregando...</p> : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Nome</th>
                        <th>CNPJ</th>
                        <th>Email</th>
                        <th>Categoria</th>
                        <th>Status</th>
                        <th>Ações</th>
                      </tr>
                    </thead>
                    <tbody>
                      {fornecedores.map(f => (
                        <tr key={f.id}>
                          <td>{f.id}</td>
                          <td>{f.nome}</td>
                          <td>{f.cnpj}</td>
                          <td>{f.email || '-'}</td>
                          <td>{f.categoria}</td>
                          <td><span className={`badge ${f.status}`}>{f.status}</span></td>
                          <td>
                            <button onClick={() => deletarFornecedor(f.id)} className="btn-danger">Deletar</button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {activeTab === 'produtos' && (
            <div className="section">
              <h2>Cadastro de Produtos</h2>
              <form onSubmit={criarProduto} className="form">
                <input type="text" placeholder="Nome do Produto *" value={novoProduto.nome} 
                  onChange={(e) => setNovoProduto({...novoProduto, nome: e.target.value})} required />
                <input type="text" placeholder="Código" value={novoProduto.codigo} 
                  onChange={(e) => setNovoProduto({...novoProduto, codigo: e.target.value})} />
                <textarea placeholder="Descrição" value={novoProduto.descricao} 
                  onChange={(e) => setNovoProduto({...novoProduto, descricao: e.target.value})} />
                <input type="number" step="0.01" placeholder="Preço Referência" value={novoProduto.precoReferencia} 
                  onChange={(e) => setNovoProduto({...novoProduto, precoReferencia: e.target.value})} />
                <select value={novoProduto.categoria} 
                  onChange={(e) => setNovoProduto({...novoProduto, categoria: e.target.value})}>
                  <option value="Materiais">Materiais</option>
                  <option value="Equipamentos">Equipamentos</option>
                  <option value="Consumíveis">Consumíveis</option>
                  <option value="Serviços">Serviços</option>
                </select>
                <button type="submit" className="btn-primary">Cadastrar Produto</button>
              </form>

              <h3>Lista de Produtos ({produtos.length})</h3>
              {loading ? <p>Carregando...</p> : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Nome</th>
                        <th>Código</th>
                        <th>Categoria</th>
                        <th>Preço Ref.</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {produtos.map(p => (
                        <tr key={p.id}>
                          <td>{p.id}</td>
                          <td>{p.nome}</td>
                          <td>{p.codigo || '-'}</td>
                          <td>{p.categoria}</td>
                          <td>{p.precoReferencia ? `R$ ${p.precoReferencia.toFixed(2)}` : '-'}</td>
                          <td><span className={`badge ${p.status}`}>{p.status}</span></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {activeTab === 'requisicoes' && (
            <div className="section">
              <h2>Criar Requisição de Compra</h2>
              <form onSubmit={criarRequisicao} className="form">
                <input type="text" placeholder="Solicitante *" value={novaRequisicao.solicitante} 
                  onChange={(e) => setNovaRequisicao({...novaRequisicao, solicitante: e.target.value})} required />
                <input type="text" placeholder="Departamento" value={novaRequisicao.departamento} 
                  onChange={(e) => setNovaRequisicao({...novaRequisicao, departamento: e.target.value})} />
                <input type="number" placeholder="Quantidade *" value={novaRequisicao.quantidade} 
                  onChange={(e) => setNovaRequisicao({...novaRequisicao, quantidade: e.target.value})} required />
                <textarea placeholder="Justificativa *" value={novaRequisicao.justificativa} 
                  onChange={(e) => setNovaRequisicao({...novaRequisicao, justificativa: e.target.value})} required />
                <select value={novaRequisicao.prioridade} 
                  onChange={(e) => setNovaRequisicao({...novaRequisicao, prioridade: e.target.value})}>
                  <option value="BAIXA">Baixa</option>
                  <option value="MEDIA">Média</option>
                  <option value="ALTA">Alta</option>
                  <option value="URGENTE">Urgente</option>
                </select>
                <button type="submit" className="btn-primary">Criar Requisição</button>
              </form>

              <h3>Lista de Requisições ({requisicoes.length})</h3>
              {loading ? <p>Carregando...</p> : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Número</th>
                        <th>Solicitante</th>
                        <th>Departamento</th>
                        <th>Quantidade</th>
                        <th>Prioridade</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {requisicoes.map(r => (
                        <tr key={r.id}>
                          <td>{r.numeroRequisicao}</td>
                          <td>{r.solicitante}</td>
                          <td>{r.departamento || '-'}</td>
                          <td>{r.quantidade}</td>
                          <td><span className={`badge priority-${r.prioridade}`}>{r.prioridade}</span></td>
                          <td><span className={`badge ${r.status}`}>{r.status}</span></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}

          {activeTab === 'api-externa' && (
            <div className="section">
              <h2>🌐 Consumo de API Externa (ViaCEP)</h2>
              <p className="description">Demonstração de integração com API externa para consulta de CEPs</p>
              
              <div className="cep-consulta">
                <input 
                  type="text" 
                  placeholder="Digite o CEP (somente números)" 
                  value={cepConsulta}
                  onChange={(e) => setCepConsulta(e.target.value.replace(/\D/g, ''))}
                  maxLength="8"
                  className="cep-input"
                />
                <button onClick={consultarCep} className="btn-primary" disabled={loading}>
                  {loading ? 'Consultando...' : 'Consultar CEP'}
                </button>
              </div>

              {dadosCep && (
                <div className="cep-resultado">
                  <h3>✅ Dados do CEP {dadosCep.cep}</h3>
                  <div className="cep-dados">
                    <p><strong>Logradouro:</strong> {dadosCep.logradouro || 'Não informado'}</p>
                    <p><strong>Bairro:</strong> {dadosCep.bairro || 'Não informado'}</p>
                    <p><strong>Cidade:</strong> {dadosCep.localidade}</p>
                    <p><strong>Estado:</strong> {dadosCep.uf}</p>
                    <p><strong>DDD:</strong> {dadosCep.ddd}</p>
                  </div>
                  <p className="info-text">
                    ℹ️ Estes dados foram obtidos da API externa ViaCEP e podem ser salvos no banco local
                  </p>
                </div>
              )}

              <div className="api-info-box">
                <h3>Como funciona</h3>
                <ol>
                  <li>O frontend faz uma requisição para o backend Spring Boot</li>
                  <li>O backend consome a API externa ViaCEP</li>
                  <li>Os dados são retornados e podem ser salvos no SQLite</li>
                  <li>Demonstra integração completa: Frontend → Backend → API Externa → Banco de Dados</li>
                </ol>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default App;



