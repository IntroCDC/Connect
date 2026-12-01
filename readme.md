# Connect RAT v2.0.0

> Ferramenta de Administração Remota (RAT) desenvolvida como projeto acadêmico para a disciplina de **Segurança da Informação**.

> [!CAUTION]
> Este software foi desenvolvido exclusivamente para fins educacionais em ambiente controlado. O uso indevido pode ser ilegal. Utilize apenas em redes privadas e computadores autorizados.

---

## Visão Geral

O **Connect** é um RAT completo escrito em Java com arquitetura Cliente-Servidor. O servidor controla remotamente um ou mais clientes conectados via TCP (porta 12345). Inclui uma GUI profissional com tema escuro, sistema de reconexão automática e mais de 60 comandos organizados em 8 categorias.

**Tecnologias:** Java 8+, Swing (GUI), OSHI (hardware), JNativeHook (keylogger), webcam-capture, Gson, JNA/JNA-Platform (DPAPI), SQLite-JDBC, Maven

---

## Como Usar

```bash
# Compilar
mvn package -DskipTests

# Iniciar o Servidor (GUI)
java -jar ConnectServer.jar

# Iniciar o Cliente (conecta ao servidor)
java -jar Connect.jar
# ou com IP personalizado:
java -jar Connect.jar 192.168.1.100
```

O servidor detecta automaticamente pelo nome do JAR (`ConnectServer.jar` = servidor, qualquer outro = cliente).

---

## Funcionalidades Completas

### 1. Extração de Dados de Navegadores (Chromium)

Suporta: **Chrome, Edge, Brave, Opera, Opera GX, Vivaldi, Chromium**

| Comando | Aliases | O que faz |
|---------|---------|-----------|
| `browserpass` | `senhas` | Extrai senhas salvas (descriptografa via DPAPI + AES-256-GCM) |
| `cookies` | `cookies [domínio]` | Extrai e descriptografa cookies com filtro opcional por domínio |
| `browserhistory` | `bhist` | Histórico de navegação com filtro de busca e limite |
| `bookmarks` | `bookmarks [filtro]` | Favoritos salvos (parse recursivo do JSON) |
| `autofill` | — | Dados de preenchimento automático, cartões de crédito e endereços |

**Como funciona a descriptografia:**
1. Lê `Local State` → extrai `os_crypt.encrypted_key` (Base64)
2. Remove prefixo "DPAPI" → descriptografa via `Crypt32Util.cryptUnprotectData()` → master key
3. Para cada valor criptografado: detecta v10/v11 → extrai IV (12 bytes) → AES-256-GCM com a master key
4. Copia banco SQLite para temp (evita lock do navegador) → consulta com SQLite-JDBC

---

### 2. Extração de Tokens e Credenciais

| Comando | Aliases | O que faz |
|---------|---------|-----------|
| `tokens` | — | Extrai tokens de Discord (regular/Canary/PTB), sessões Telegram, contas Steam, senhas FileZilla, detecta Spotify e GitHub Desktop |
| `credentials` | `credman` | Executa `cmdkey /list`, `vaultcmd /list`, `whoami /all` |
| `wifipass` | — | Senhas de redes Wi-Fi salvas via `netsh wlan show profile` |
| `sshkey` | — | Extrai chaves SSH do diretório `~/.ssh` |

**Tokens Discord:** Busca via regex em arquivos LevelDB `.ldb`/`.log`:
- Token normal: `[\w-]{24}\.[\w-]{6}\.[\w-]{27,}`
- Token MFA: `mfa\.[\w-]{84,}`

---

### 3. Reconhecimento de Rede

| Comando | Aliases | O que faz |
|---------|---------|-----------|
| `netinfo` | — | Interfaces de rede, IPs, MACs, gateway, DNS |
| `netrecon` | `nrecon` | Reconhecimento completo: ARP, netstat, DNS cache, compartilhamentos, rotas, firewall, enumeração de hosts |
| `portscan` | — | Scanner de portas multi-thread com detecção de serviços |
| `envvars` | `env` | Variáveis de ambiente do sistema |
| `startup` | — | Programas de inicialização, registro, serviços |
| `sysmonitor` | `monitor` | Monitoramento em tempo real de CPU, RAM, disco (via OSHI) |
| `hash` | — | Hash de arquivos (MD5, SHA-1, SHA-256) |
| `recent` | `recent [limite]` | Arquivos recentes do Windows, Desktop, Documents, Downloads |

---

### 4. Sequências Automatizadas

| Comando | Aliases | O que faz |
|---------|---------|-----------|
| `recon` | `fullrecon` | Executa **12 módulos em sequência**: info, netinfo, netrecon, wifipass, env, startup, browserpass, tokens, cookies, browserhistory, credentials, recent. Exibe relatório completo com timestamps e estatísticas |
| `collect` | — | Varre e compacta em ZIP: chaves SSH, documentos (doc/pdf/txt/xlsx), chaves criptográficas (pem/ppk/cer), configs (cfg/ini/env), bancos de dados (db/sqlite), configs de apps (FileZilla/git/npm/docker/aws/kube), histórico RDP, bookmarks. Limites: 50MB por arquivo, 200MB total |

---

### 5. Sustos e Pranks

#### Jumpscares (`jumpscare` / `scare`)

| Sub-comando | Efeito |
|-------------|--------|
| `jumpscare bsod` | Tela Azul da Morte falsa (réplica do Windows) |
| `jumpscare skull` | Caveira com olhos vermelhos + "YOU'VE BEEN HACKED" |
| `jumpscare melt` | Captura a tela e derrete pixel por pixel |
| `jumpscare glitch` | Efeito de interferência/static com blocos coloridos |
| `jumpscare eyes` | 6-13 pares de olhos vermelhos que seguem o cursor |
| `jumpscare message` | Mensagens assustadoras aparecendo e sumindo ("I can see you...", "Behind you...") |
| `jumpscare matrix` | Chuva de caracteres verde estilo Matrix com katakana |
| `jumpscare crack` | Efeito de tela rachada com ponto de impacto |
| `jumpscare red` | Flash vermelho pulsante na tela inteira |
| `jumpscare all` | Ativa vários efeitos ao mesmo tempo |
| `jumpscare stop` | Para todos os efeitos |

#### Pranks de Tela (`screenprank` / `prank`)

| Sub-comando | Efeito |
|-------------|--------|
| `prank flip` | Inverte a tela de cabeça para baixo |
| `prank shake` | Tela tremendo (screenshot balançando) |
| `prank freeze` | Congela a tela (screenshot estático + cursor invisível) |
| `prank pixel` | Pixeliza a tela gradualmente (1px → 60px) |
| `prank rainbow` | Overlay de arco-íris pulsante translúcido |
| `prank cursor` | Rastro colorido arco-íris seguindo o cursor |
| `prank rain` | Chuva de texto hacker caindo pela tela |
| `prank stop` | Para todos os pranks |

#### Duck Hunt (`duckhunt` / `duck`)

| Sub-comando | Efeito |
|-------------|--------|
| `duckhunt start` | Pato animado aparece e caminha pela tela roubando arquivos do Desktop. Desenhado com Java2D (corpo amarelo, bico laranja, pés animados). Mostra balão "QUACK! Peguei!" e fica mais gordo a cada arquivo roubado. Badge vermelho com contagem |
| `duckhunt stop` | Para o pato |
| `duckhunt restore` | Restaura todos os arquivos roubados de volta ao Desktop |

---

### 6. Criptografia de Arquivos

| Comando | O que faz |
|---------|-----------|
| `encrypt <arquivo> <senha>` | Criptografa arquivo com AES-256-GCM (PBKDF2 + salt aleatório). Gera arquivo `.locked` |
| `decrypt <arquivo.locked> <senha>` | Descriptografa arquivo `.locked` com a senha correta |
| `encrypt folder <pasta> <senha>` | Criptografa todos os arquivos de uma pasta recursivamente |
| `decrypt folder <pasta> <senha>` | Descriptografa todos os `.locked` de uma pasta |
| `encrypt ransom` | Exibe nota de resgate visual estilo ransomware (demo educacional) com caveira animada |

**Formato do arquivo `.locked`:**
```
[CONN magic 4B][salt 16B][IV 12B][dados criptografados AES-256-GCM]
```

---

### 7. Monitoramento Visual

| Comando | O que faz |
|---------|-----------|
| `screen [monitor]` | Captura screenshot do monitor especificado |
| `screen [monitor] [fps]` | Transmissão de tela ao vivo |
| `webcam [camera]` | Captura foto da webcam |
| `webcam [camera] [fps]` | Transmissão de webcam ao vivo |
| `history screen/webcam` | Histórico de capturas |
| `livestopper screen/webcam` | Para transmissão ao vivo |
| `quality` | Ajusta qualidade JPG |
| `control` | Controle remoto interativo (mouse + teclado) |

---

### 8. Comunicação e Espionagem

| Comando | O que faz |
|---------|-----------|
| `msg <texto>` | Envia popup de mensagem para o alvo |
| `ask <pergunta>` | Envia popup com pergunta (recebe resposta) |
| `chat` | Chat de texto em tempo real |
| `voice <texto>` | Text-to-Speech no PC do alvo |
| `audio [segundos]` | Grava áudio do microfone do alvo |
| `audio controls` | Chat de voz bidirecional |
| `keylogger` | Liga/desliga captura de teclas (JNativeHook) |
| `clipboard` | Captura ou define o clipboard do alvo |
| `type <texto>` | Digita texto no teclado do alvo |

---

### 9. Controle do Sistema

| Comando | O que faz |
|---------|-----------|
| `functions shutdown` | Desliga o PC |
| `functions restart` | Reinicia o PC |
| `functions logoff` | Faz logoff do usuário |
| `functions desktop` | Mostra/esconde área de trabalho |
| `functions explorer` | Abre o Explorer |
| `functions killexplorer` | Mata o processo do Explorer |
| `functions stress` | Stress test (CPU + memória) |
| `functions beep` | Emite beep com frequência aleatória |
| `functions mousebug` | Move o mouse aleatoriamente + cliques |
| `functions keyboardbug` | Pressiona teclas aleatórias |
| `functions rickroll` | Abre o Rickroll no navegador |
| `functions mkdirs` | Cria milhares de pastas |
| `wallpaper <arquivo>` | Troca o papel de parede |
| `ddos <ip:porta> <threads>` | Ataque UDP Flood |
| `shell` | Shell reversa interativa persistente |

---

### 10. Gerenciador de Arquivos

| Comando | O que faz |
|---------|-----------|
| `ls` | Lista arquivos e pastas |
| `cd <pasta>` | Navega para pasta |
| `cd ..` | Volta uma pasta |
| `cd user.home` / `cd user.dir` | Atalhos de navegação |
| `mkdir <nome>` | Cria pasta |
| `copy <origem>-/-<destino>` | Copia arquivo/pasta |
| `move <origem>-/-<destino>` | Move arquivo/pasta |
| `del <caminho>` | Exclui arquivo/pasta |
| `view <arquivo>` | Visualiza conteúdo de arquivo texto |
| `fileinfo <arquivo>` | Detalhes do arquivo (tamanho, datas, permissões) |
| `findfile <nome>` | Busca arquivos por nome |
| `open <caminho>` | Abre arquivo/pasta no sistema |
| `receive <caminho>` | Recebe arquivo do alvo para o servidor |
| `send <caminho>` | Envia arquivo do servidor para o alvo |
| `download <url>` | Baixa arquivo da internet no alvo |
| `zip <caminho>` | Compacta arquivo/pasta |
| `unzip <arquivo>` | Descompacta arquivo .zip |
| `destroyeverything` | Apaga tudo (irreversível) |

---

### 11. Gestão de Processos

| Comando | O que faz |
|---------|-----------|
| `cmd <comando>` / `console` | Executa comando no terminal do alvo |
| `exec <id> <comando>` | Executa comando em processo específico |
| `listprocess` | Lista processos em execução |
| `kill <id>` | Mata um processo |
| `log <id>` | Visualiza logs de um processo |
| `gc` | Libera memória (garbage collection) |

---

### 12. Informações do Sistema

| Comando | O que faz |
|---------|-----------|
| `info` | Informações completas do sistema (OS, CPU, RAM, disco, rede, Java) |
| `ping` | Testa latência da conexão |
| `debug` | Informações de debug |
| `close` | Desconecta o cliente |
| `restart` | Reinicia o cliente |
| `uninstall` | Remove o cliente |

---

## Interface do Servidor (GUI)

A GUI possui **8 abas** com tema escuro neon:

| Aba | Descrição |
|-----|-----------|
| **Dashboard** | Cards de estatísticas (clientes, uptime, upload/download), log de atividades em tempo real |
| **Comandos & Logs** | Terminal de comandos com autocomplete, ações rápidas, logs formatados |
| **Clientes** | Tabela de clientes conectados com seleção |
| **Segurança** | 25+ tool cards organizados por categoria (Recon, Extração, Rede, Sistema) |
| **Tela & Webcam** | Controles de captura e transmissão com seletor de monitor/câmera e FPS |
| **Mensagens** | 3 seções: Comunicação (msg/chat/type), Espionagem (keylogger/clipboard), Áudio (voz/gravar/TTS) |
| **Arquivos** | Explorador de arquivos com barra de caminho, sidebar de acesso rápido, 4 painéis de operações |
| **Funções** | 4 quadrantes: Sustos & Pranks, Tela & Criptografia, Controle do Sistema, Caos & Diversão |

**Recursos da GUI:**
- Tema escuro Nimbus customizado com paleta neon (azul, verde, vermelho, amarelo, roxo, cyan)
- Overlay Matrix Rain (F12)
- Autocomplete inteligente de comandos
- Barra de status com métricas de rede em tempo real
- Botões com hover animado e bordas coloridas por categoria

---

## Conexão

- **Protocolo:** TCP raw socket na porta 12345
- **Reconexão automática:** Backoff exponencial com jitter (5s → 60s máx)
- **Keep-alive:** TCP KeepAlive + TcpNoDelay habilitados
- **Timeout:** 10s de timeout na conexão
- **Handshake:** Troca de informações do sistema na conexão

---

## Distribuição

O cliente pode ser distribuído como:
- JAR standalone (uber-JAR via Maven Shade Plugin)
- Plugin de Minecraft: **Bukkit**, **BungeeCord**, **Fabric**, **Sponge**, **Velocity**

---

## Estrutura do Projeto

```
src/main/java/br/com/introcdc/connect/
├── Connect.java                          # Entrada principal
├── client/
│   ├── ConnectClient.java                # Lógica do cliente + reconexão
│   ├── command/
│   │   ├── ClientCommand.java            # Classe base abstrata
│   │   └── ClientCommandEnum.java        # Registro de todos os comandos
│   ├── commands/
│   │   ├── audio/                        # Gravação e reprodução
│   │   ├── control/                      # DDoS, funções, mouse, teclado, wallpaper
│   │   ├── file/                         # Navegação, manipulação, transferência
│   │   ├── image/                        # Screenshot, webcam, live stream
│   │   ├── info/                         # Info, ping, debug, restart
│   │   ├── message/                      # Chat, voz, keylogger, clipboard
│   │   ├── prank/                        # Jumpscares, duck hunt, encrypt, screen pranks
│   │   ├── process/                      # Exec, kill, listprocess
│   │   └── security/                     # Browser data, tokens, recon, WiFi, etc.
│   ├── components/                       # Lógica interna (audio, chat, files, install)
│   ├── remote/                           # Eventos remotos
│   └── server/                           # Plugins Minecraft (Bukkit, Bungee, etc.)
└── server/
    ├── ConnectServer.java                # Lógica do servidor
    ├── command/                           # Comandos do servidor
    ├── commands/                          # Implementações (FPS, mouse, controle)
    ├── components/                        # Componentes (audio, controle, arquivo, imagem)
    ├── connection/                        # ClientHandler, KeepAlive
    └── gui/
        ├── ServerGUI.java                # GUI completa (~1800 linhas, 8 abas)
        └── InteractiveImagePanel.java    # Painel interativo de imagem
```

---

## Dependências

| Biblioteca | Versão | Uso |
|-----------|--------|-----|
| OSHI | 6.4.6 | Informações de hardware (CPU, RAM, disco) |
| JNativeHook | 2.2.2 | Keylogger global (captura de teclas) |
| webcam-capture | 0.3.12 | Captura de webcam |
| Gson | 2.10.1 | Parse de JSON (bookmarks, Local State) |
| JNA + JNA-Platform | 5.13.0 | DPAPI (descriptografia de senhas do navegador) |
| SQLite-JDBC | 3.42.0.0 | Leitura de bancos do Chrome (Login Data, Cookies, History) |
| SLF4J | 2.0.9 | Logging |

---

## Dicas para a Apresentação

1. **Demo mais impactante:** Execute `recon` (fullrecon) — roda 12 módulos de uma vez e mostra tudo que pode ser extraído
2. **Visual impressionante:** Use os jumpscares (`jumpscare bsod`, `jumpscare melt`, `jumpscare skull`) para demonstrar overlays gráficos
3. **Diversão:** Solte o pato (`duckhunt start`) e mostre ele roubando arquivos do Desktop
4. **Ransomware demo:** Use `encrypt folder Desktop senha123` + `encrypt ransom` para demonstrar criptografia
5. **Espionagem:** `browserpass` + `tokens` + `cookies` mostram o quanto de informação está salva no navegador
6. **Coleta massiva:** `collect` empacota tudo em um ZIP (SSH keys, documentos, configs, credenciais)
7. **Screen pranks:** `prank flip` + `prank shake` + `prank pixel` são ótimos para demonstrar controle visual

---

*Projeto acadêmico de Segurança da Informação — Connect RAT v2.0.0*
