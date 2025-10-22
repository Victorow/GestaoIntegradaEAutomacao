import React, { useState, useEffect } from 'react';
import {
  StyleSheet,
  Text,
  View,
  ScrollView,
  TextInput,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
  SafeAreaView,
  StatusBar
} from 'react-native';
import axios from 'axios';

const API_URL = 'http://192.168.15.115:8080/api';

export default function App() {
  const [activeTab, setActiveTab] = useState('home');
  const [apiStatus, setApiStatus] = useState(null);
  const [fornecedores, setFornecedores] = useState([]);
  const [produtos, setProdutos] = useState([]);
  const [requisicoes, setRequisicoes] = useState([]);
  const [estatisticas, setEstatisticas] = useState({});
  const [loading, setLoading] = useState(false);
  const [cepConsulta, setCepConsulta] = useState('');
  const [dadosCep, setDadosCep] = useState(null);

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
    codigo: '',
    descricao: '',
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
      setApiStatus({ status: 'offline', message: 'Erro ao conectar' });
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
      Alert.alert('Erro', 'Não foi possível carregar fornecedores');
    }
    setLoading(false);
  };

  const carregarProdutos = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_URL}/produtos`);
      setProdutos(response.data);
    } catch (error) {
      Alert.alert('Erro', 'Não foi possível carregar produtos');
    }
    setLoading(false);
  };

  const carregarRequisicoes = async () => {
    setLoading(true);
    try {
      const response = await axios.get(`${API_URL}/requisicoes`);
      setRequisicoes(response.data);
    } catch (error) {
      Alert.alert('Erro', 'Não foi possível carregar requisições');
    }
    setLoading(false);
  };

  const criarFornecedor = async () => {
    if (!novoFornecedor.nome || !novoFornecedor.cnpj) {
      Alert.alert('Atenção', 'Preencha os campos obrigatórios');
      return;
    }

    setLoading(true);
    try {
      await axios.post(`${API_URL}/fornecedores`, novoFornecedor);
      Alert.alert('Sucesso', 'Fornecedor cadastrado com sucesso!');
      setNovoFornecedor({ nome: '', cnpj: '', email: '', telefone: '', categoria: 'Materiais' });
      carregarFornecedores();
      carregarEstatisticas();
    } catch (error) {
      Alert.alert('Erro', 'Falha ao cadastrar fornecedor');
    }
    setLoading(false);
  };

  const criarProduto = async () => {
    if (!novoProduto.nome) {
      Alert.alert('Atenção', 'Nome do produto é obrigatório');
      return;
    }

    setLoading(true);
    try {
      await axios.post(`${API_URL}/produtos`, {
        ...novoProduto,
        precoReferencia: parseFloat(novoProduto.precoReferencia) || 0
      });
      Alert.alert('Sucesso', 'Produto cadastrado com sucesso!');
      setNovoProduto({ nome: '', codigo: '', descricao: '', precoReferencia: '', categoria: 'Materiais' });
      carregarProdutos();
      carregarEstatisticas();
    } catch (error) {
      Alert.alert('Erro', 'Falha ao cadastrar produto');
    }
    setLoading(false);
  };

  const criarRequisicao = async () => {
    if (!novaRequisicao.solicitante || !novaRequisicao.quantidade) {
      Alert.alert('Atenção', 'Preencha os campos obrigatórios');
      return;
    }

    setLoading(true);
    try {
      await axios.post(`${API_URL}/requisicoes`, {
        ...novaRequisicao,
        quantidade: parseInt(novaRequisicao.quantidade)
      });
      Alert.alert('Sucesso', 'Requisição criada com sucesso!');
      setNovaRequisicao({ solicitante: '', departamento: '', quantidade: '', justificativa: '', prioridade: 'MEDIA' });
      carregarRequisicoes();
      carregarEstatisticas();
    } catch (error) {
      Alert.alert('Erro', 'Falha ao criar requisição');
    }
    setLoading(false);
  };

  const consultarCep = async () => {
    if (!cepConsulta || cepConsulta.length !== 8) {
      Alert.alert('Atenção', 'Digite um CEP válido (8 dígitos)');
      return;
    }

    setLoading(true);
    try {
      const response = await axios.get(`${API_URL}/externa/cep/${cepConsulta}`);
      setDadosCep(response.data);
      Alert.alert('Sucesso', 'CEP consultado com sucesso!');
    } catch (error) {
      Alert.alert('Erro', 'CEP não encontrado');
      setDadosCep(null);
    }
    setLoading(false);
  };

  useEffect(() => {
    if (activeTab === 'fornecedores') carregarFornecedores();
    if (activeTab === 'produtos') carregarProdutos();
    if (activeTab === 'requisicoes') carregarRequisicoes();
  }, [activeTab]);

  const renderHome = () => (
    <View style={styles.content}>
      <View style={styles.statusCard}>
        <Text style={styles.cardTitle}>Status da API</Text>
        {apiStatus ? (
          <>
            <Text style={[styles.statusBadge, apiStatus.status === 'online' ? styles.statusOnline : styles.statusOffline]}>
              {apiStatus.status === 'online' ? '✅ Online' : '❌ Offline'}
            </Text>
            <Text style={styles.statusText}>Versão: {apiStatus.version}</Text>
            <Text style={styles.statusText}>Banco: {apiStatus.database?.type}</Text>
          </>
        ) : (
          <Text>Carregando...</Text>
        )}
      </View>

      <View style={styles.statsContainer}>
        <View style={styles.statCard}>
          <Text style={styles.statIcon}>👥</Text>
          <Text style={styles.statNumber}>{estatisticas.fornecedores?.total || 0}</Text>
          <Text style={styles.statLabel}>Fornecedores</Text>
          <Text style={styles.statDetail}>Ativos: {estatisticas.fornecedores?.ativos || 0}</Text>
        </View>

        <View style={styles.statCard}>
          <Text style={styles.statIcon}>📦</Text>
          <Text style={styles.statNumber}>{estatisticas.produtos?.total || 0}</Text>
          <Text style={styles.statLabel}>Produtos</Text>
          <Text style={styles.statDetail}>Est. Baixo: {estatisticas.produtos?.estoque_baixo || 0}</Text>
        </View>

        <View style={styles.statCard}>
          <Text style={styles.statIcon}>📋</Text>
          <Text style={styles.statNumber}>{estatisticas.requisicoes?.total || 0}</Text>
          <Text style={styles.statLabel}>Requisições</Text>
          <Text style={styles.statDetail}>Pendentes: {estatisticas.requisicoes?.pendentes || 0}</Text>
        </View>
      </View>
    </View>
  );

  const renderFornecedores = () => (
    <View style={styles.content}>
      <Text style={styles.sectionTitle}>Cadastro de Fornecedores</Text>

      <TextInput
        style={styles.input}
        placeholder="Nome *"
        value={novoFornecedor.nome}
        onChangeText={(text) => setNovoFornecedor({ ...novoFornecedor, nome: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="CNPJ *"
        value={novoFornecedor.cnpj}
        onChangeText={(text) => setNovoFornecedor({ ...novoFornecedor, cnpj: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Email"
        value={novoFornecedor.email}
        onChangeText={(text) => setNovoFornecedor({ ...novoFornecedor, email: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Telefone"
        value={novoFornecedor.telefone}
        onChangeText={(text) => setNovoFornecedor({ ...novoFornecedor, telefone: text })}
      />

      <TouchableOpacity style={styles.button} onPress={criarFornecedor} disabled={loading}>
        <Text style={styles.buttonText}>{loading ? 'Cadastrando...' : 'Cadastrar Fornecedor'}</Text>
      </TouchableOpacity>

      <Text style={styles.listTitle}>Lista de Fornecedores ({fornecedores.length})</Text>
      {fornecedores.map((f) => (
        <View key={f.id} style={styles.listItem}>
          <Text style={styles.listItemTitle}>{f.nome}</Text>
          <Text style={styles.listItemText}>CNPJ: {f.cnpj}</Text>
          <Text style={styles.listItemText}>Categoria: {f.categoria}</Text>
          <View style={[styles.badge, f.status === 'ATIVO' ? styles.badgeActive : styles.badgeInactive]}>
            <Text style={styles.badgeText}>{f.status}</Text>
          </View>
        </View>
      ))}
    </View>
  );

  const renderProdutos = () => (
    <View style={styles.content}>
      <Text style={styles.sectionTitle}>Cadastro de Produtos</Text>

      <TextInput
        style={styles.input}
        placeholder="Nome do Produto *"
        value={novoProduto.nome}
        onChangeText={(text) => setNovoProduto({ ...novoProduto, nome: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Código"
        value={novoProduto.codigo}
        onChangeText={(text) => setNovoProduto({ ...novoProduto, codigo: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Descrição"
        value={novoProduto.descricao}
        onChangeText={(text) => setNovoProduto({ ...novoProduto, descricao: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Preço Referência"
        keyboardType="numeric"
        value={novoProduto.precoReferencia}
        onChangeText={(text) => setNovoProduto({ ...novoProduto, precoReferencia: text })}
      />

      <TouchableOpacity style={styles.button} onPress={criarProduto} disabled={loading}>
        <Text style={styles.buttonText}>{loading ? 'Cadastrando...' : 'Cadastrar Produto'}</Text>
      </TouchableOpacity>

      <Text style={styles.listTitle}>Lista de Produtos ({produtos.length})</Text>
      {produtos.map((p) => (
        <View key={p.id} style={styles.listItem}>
          <Text style={styles.listItemTitle}>{p.nome}</Text>
          <Text style={styles.listItemText}>Código: {p.codigo || '-'}</Text>
          <Text style={styles.listItemText}>Preço: {p.precoReferencia ? `R$ ${p.precoReferencia.toFixed(2)}` : '-'}</Text>
          <View style={[styles.badge, p.status === 'ATIVO' ? styles.badgeActive : styles.badgeInactive]}>
            <Text style={styles.badgeText}>{p.status}</Text>
          </View>
        </View>
      ))}
    </View>
  );

  const renderRequisicoes = () => (
    <View style={styles.content}>
      <Text style={styles.sectionTitle}>Criar Requisição de Compra</Text>

      <TextInput
        style={styles.input}
        placeholder="Solicitante *"
        value={novaRequisicao.solicitante}
        onChangeText={(text) => setNovaRequisicao({ ...novaRequisicao, solicitante: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Departamento"
        value={novaRequisicao.departamento}
        onChangeText={(text) => setNovaRequisicao({ ...novaRequisicao, departamento: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Quantidade *"
        keyboardType="numeric"
        value={novaRequisicao.quantidade}
        onChangeText={(text) => setNovaRequisicao({ ...novaRequisicao, quantidade: text })}
      />
      <TextInput
        style={styles.input}
        placeholder="Justificativa *"
        value={novaRequisicao.justificativa}
        onChangeText={(text) => setNovaRequisicao({ ...novaRequisicao, justificativa: text })}
      />

      <TouchableOpacity style={styles.button} onPress={criarRequisicao} disabled={loading}>
        <Text style={styles.buttonText}>{loading ? 'Criando...' : 'Criar Requisição'}</Text>
      </TouchableOpacity>

      <Text style={styles.listTitle}>Lista de Requisições ({requisicoes.length})</Text>
      {requisicoes.map((r) => (
        <View key={r.id} style={styles.listItem}>
          <Text style={styles.listItemTitle}>Req. {r.numeroRequisicao}</Text>
          <Text style={styles.listItemText}>Solicitante: {r.solicitante}</Text>
          <Text style={styles.listItemText}>Quantidade: {r.quantidade}</Text>
          <View style={[styles.badge, styles.badgePending]}>
            <Text style={styles.badgeText}>{r.status}</Text>
          </View>
        </View>
      ))}
    </View>
  );

  const renderApiExterna = () => (
    <View style={styles.content}>
      <Text style={styles.sectionTitle}>🌐 Consulta de CEP (API Externa)</Text>
      <Text style={styles.description}>Integração com ViaCEP</Text>

      <TextInput
        style={styles.input}
        placeholder="Digite o CEP (8 dígitos)"
        keyboardType="numeric"
        maxLength={8}
        value={cepConsulta}
        onChangeText={setCepConsulta}
      />

      <TouchableOpacity style={styles.button} onPress={consultarCep} disabled={loading}>
        <Text style={styles.buttonText}>{loading ? 'Consultando...' : 'Consultar CEP'}</Text>
      </TouchableOpacity>

      {dadosCep && (
        <View style={styles.cepResult}>
          <Text style={styles.cepTitle}>✅ Dados do CEP {dadosCep.cep}</Text>
          <Text style={styles.cepText}>Logradouro: {dadosCep.logradouro || 'Não informado'}</Text>
          <Text style={styles.cepText}>Bairro: {dadosCep.bairro || 'Não informado'}</Text>
          <Text style={styles.cepText}>Cidade: {dadosCep.localidade}</Text>
          <Text style={styles.cepText}>Estado: {dadosCep.uf}</Text>
          <Text style={styles.infoText}>ℹ️ Dados da API externa salvos no banco</Text>
        </View>
      )}
    </View>
  );

  return (
    <SafeAreaView style={styles.container}>
      <StatusBar barStyle="light-content" backgroundColor="#667eea" />
      
      <View style={styles.header}>
        <Text style={styles.headerTitle}>🏢 Gestão de Compras</Text>
        <Text style={styles.platformBadge}>📱 MOBILE</Text>
      </View>

      <View style={styles.tabs}>
        <TouchableOpacity
          style={[styles.tab, activeTab === 'home' && styles.tabActive]}
          onPress={() => setActiveTab('home')}
        >
          <Text style={[styles.tabText, activeTab === 'home' && styles.tabTextActive]}>🏠 Início</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={[styles.tab, activeTab === 'fornecedores' && styles.tabActive]}
          onPress={() => setActiveTab('fornecedores')}
        >
          <Text style={[styles.tabText, activeTab === 'fornecedores' && styles.tabTextActive]}>👥 Fornec.</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={[styles.tab, activeTab === 'produtos' && styles.tabActive]}
          onPress={() => setActiveTab('produtos')}
        >
          <Text style={[styles.tabText, activeTab === 'produtos' && styles.tabTextActive]}>📦 Produtos</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={[styles.tab, activeTab === 'requisicoes' && styles.tabActive]}
          onPress={() => setActiveTab('requisicoes')}
        >
          <Text style={[styles.tabText, activeTab === 'requisicoes' && styles.tabTextActive]}>📋 Req.</Text>
        </TouchableOpacity>
        <TouchableOpacity
          style={[styles.tab, activeTab === 'api-externa' && styles.tabActive]}
          onPress={() => setActiveTab('api-externa')}
        >
          <Text style={[styles.tabText, activeTab === 'api-externa' && styles.tabTextActive]}>🌐 CEP</Text>
        </TouchableOpacity>
      </View>

      <ScrollView style={styles.scrollView}>
        {activeTab === 'home' && renderHome()}
        {activeTab === 'fornecedores' && renderFornecedores()}
        {activeTab === 'produtos' && renderProdutos()}
        {activeTab === 'requisicoes' && renderRequisicoes()}
        {activeTab === 'api-externa' && renderApiExterna()}
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  header: {
    backgroundColor: '#667eea',
    padding: 20,
    paddingTop: 40,
    alignItems: 'center',
  },
  headerTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: 'white',
  },
  platformBadge: {
    backgroundColor: '#764ba2',
    color: 'white',
    paddingHorizontal: 15,
    paddingVertical: 5,
    borderRadius: 15,
    marginTop: 10,
    fontWeight: 'bold',
  },
  tabs: {
    flexDirection: 'row',
    backgroundColor: 'white',
    padding: 10,
    borderBottomWidth: 1,
    borderBottomColor: '#e0e0e0',
  },
  tab: {
    flex: 1,
    padding: 10,
    alignItems: 'center',
    borderRadius: 8,
  },
  tabActive: {
    backgroundColor: '#667eea',
  },
  tabText: {
    fontSize: 12,
    color: '#666',
    fontWeight: '600',
  },
  tabTextActive: {
    color: 'white',
  },
  scrollView: {
    flex: 1,
  },
  content: {
    padding: 15,
  },
  statusCard: {
    backgroundColor: '#667eea',
    padding: 20,
    borderRadius: 12,
    marginBottom: 20,
  },
  cardTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: 'white',
    marginBottom: 10,
  },
  statusBadge: {
    fontSize: 18,
    fontWeight: 'bold',
    padding: 10,
    borderRadius: 8,
    marginVertical: 10,
  },
  statusOnline: {
    backgroundColor: '#10b981',
    color: 'white',
  },
  statusOffline: {
    backgroundColor: '#ef4444',
    color: 'white',
  },
  statusText: {
    color: 'white',
    fontSize: 14,
    marginTop: 5,
  },
  statsContainer: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    gap: 10,
  },
  statCard: {
    flex: 1,
    backgroundColor: '#764ba2',
    padding: 15,
    borderRadius: 12,
    alignItems: 'center',
  },
  statIcon: {
    fontSize: 30,
    marginBottom: 5,
  },
  statNumber: {
    fontSize: 32,
    fontWeight: 'bold',
    color: 'white',
  },
  statLabel: {
    fontSize: 12,
    color: 'white',
    marginTop: 5,
  },
  statDetail: {
    fontSize: 10,
    color: 'white',
    marginTop: 3,
  },
  sectionTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#667eea',
    marginBottom: 15,
  },
  description: {
    fontSize: 14,
    color: '#666',
    marginBottom: 15,
  },
  input: {
    backgroundColor: 'white',
    padding: 12,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#e0e0e0',
    marginBottom: 10,
    fontSize: 16,
  },
  button: {
    backgroundColor: '#667eea',
    padding: 15,
    borderRadius: 8,
    alignItems: 'center',
    marginVertical: 10,
  },
  buttonText: {
    color: 'white',
    fontSize: 16,
    fontWeight: 'bold',
  },
  listTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#764ba2',
    marginTop: 20,
    marginBottom: 10,
  },
  listItem: {
    backgroundColor: 'white',
    padding: 15,
    borderRadius: 8,
    marginBottom: 10,
    borderLeftWidth: 4,
    borderLeftColor: '#667eea',
  },
  listItemTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#333',
    marginBottom: 5,
  },
  listItemText: {
    fontSize: 14,
    color: '#666',
    marginTop: 3,
  },
  badge: {
    alignSelf: 'flex-start',
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 12,
    marginTop: 8,
  },
  badgeActive: {
    backgroundColor: '#10b981',
  },
  badgeInactive: {
    backgroundColor: '#6b7280',
  },
  badgePending: {
    backgroundColor: '#f59e0b',
  },
  badgeText: {
    color: 'white',
    fontSize: 12,
    fontWeight: 'bold',
  },
  cepResult: {
    backgroundColor: '#f0fdf4',
    padding: 20,
    borderRadius: 12,
    borderWidth: 2,
    borderColor: '#10b981',
    marginTop: 20,
  },
  cepTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#10b981',
    marginBottom: 15,
  },
  cepText: {
    fontSize: 14,
    color: '#333',
    marginBottom: 8,
  },
  infoText: {
    backgroundColor: '#dbeafe',
    padding: 10,
    borderRadius: 8,
    marginTop: 10,
    fontSize: 12,
    color: '#1e40af',
  },
});



