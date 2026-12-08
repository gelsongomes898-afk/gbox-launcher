# GBOX Terminal

Terminal Android modular inspirado no Termux, desenvolvido em **Kotlin + Jetpack Compose** com tema **AMOLED Preto & Roxo Neon**.

## Proposta
O **GBOX Terminal** une duas áreas integradas no mesmo aplicativo:
1. **Terminal & Código:** Emulador de terminal com shell real (PTY), gerenciamento de sessões, pacotes e edição de código.
2. **Preview ao Vivo ("Como ficou"):** Painel em tempo real para executar e visualizar projetos criados dentro do terminal (como apps, interfaces e launchers).

## Arquitetura Modular
- `:app` — Módulo principal e navegação
- `:core:designsystem` — Tema AMOLED preto e roxo neon
- `:core:pty` — Motor nativo PTY / shell (JNI/C++)
- `:core:bootstrap` — Ambiente Linux e gerenciamento de pacotes
- `:core:filesystem` — Workspace e arquivos dos projetos
- `:core:shizuku` — Integração opcional com Shizuku
- `:feature:terminal` — Tela do terminal e barra de teclas extras
- `:feature:editor` — Editor de código
- `:feature:preview` — Renderização / preview em tempo real
- `:feature:workspace` — Modo dividido (Terminal/Código + Preview)
