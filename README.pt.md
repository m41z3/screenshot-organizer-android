<p align="center">
  <img src="docs/pt/banner.png" alt="Screenshot Organizer: transforma uma pasta de capturas sem fim em sessões fáceis de organizar">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.id.md">Bahasa Indonesia</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <b>Português</b> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.ar.md">العربية</a> ·
  <a href="README.ur.md">اردو</a> ·
  <a href="README.hi.md">हिन्दी</a> ·
  <a href="README.bn.md">বাংলা</a> ·
  <a href="README.zh.md">简体中文</a>
</p>

<p align="center">
  <a href="https://github.com/m41z3/screenshot-organizer-android/releases/latest"><img src="https://img.shields.io/badge/Baixar-APK-12544B?style=for-the-badge&logo=android&logoColor=white" alt="Baixar: APK"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-23806F?style=for-the-badge" alt="Android 11 ou posterior">
  <img src="https://img.shields.io/badge/Acesso_%C3%A0_internet-nenhum-23806F?style=for-the-badge" alt="Acesso à internet: nenhum">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Licen%C3%A7a-GPL--3.0-23806F?style=for-the-badge" alt="Licença: GPL 3.0"></a>
</p>

<p align="center">
  <a href="#o-problema">O problema</a> ·
  <a href="#a-ideia">A ideia</a> ·
  <a href="#como-funciona">Como funciona</a> ·
  <a href="#recursos">Recursos</a> ·
  <a href="#instalação">Instalação</a> ·
  <a href="#privacidade">Privacidade</a> ·
  <a href="#transparência">Transparência</a>
</p>

## O problema

Uma captura de tela é o jeito mais rápido de guardar algo: uma rota, um produto, uma receita, um passo de um tutorial. Também é o jeito mais rápido de perder, porque o Android coloca todas as capturas na mesma pasta. Depois de alguns meses, há milhares de imagens sem nenhuma ordem, e organizá-las uma a uma é tão cansativo que quase ninguém faz isso.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/pt/problem-dark.svg">
  <img src="docs/pt/problem-light.svg" width="100%" alt="Antes: uma pasta com milhares de capturas misturadas. Depois: sessões organizadas nas pastas Viagem, Moradia e Receitas.">
</picture></p>

## A ideia

Raramente fazemos uma captura só. Enquanto você planeja uma viagem ou compara sofás, faz várias em poucos minutos e depois nenhuma por um tempo. O Screenshot Organizer parte dessa ideia:

> <b>Capturas relacionadas foram feitas em momentos próximos.</b> Uma sessão é um bloco de capturas seguidas, e uma pausa mais longa inicia a próxima.

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/pt/timeline-dark.svg">
  <img src="docs/pt/timeline-light.svg" width="100%" alt="Uma linha do tempo com três sessões de capturas separadas por pausas longas.">
</picture></p>

Assim, você não organiza mais milhares de imagens, e sim um número bem menor de sessões. Você reconhece cada uma pelas miniaturas, pelo horário e pelos apps de origem.

Às vezes, porém, o que combina fica espalhado por muitos meses, como tudo o que você guardou de um mesmo app. Para isso existe a <b>viagem no tempo</b>: você <b>explora</b> capturas semelhantes em todas as sessões e vê quando foram feitas. O <b>diário de viagem</b> transforma a exploração em <b>seleção</b>. Ele lembra cada imagem visitada, e você decide quais mover juntas.

E se você só se lembra do que estava escrito numa captura, a <b>pesquisa</b> a encontra pelo texto, mesmo entre capturas que você nunca organizou. O reconhecimento de texto do seu celular já as leu para você.

## Como funciona

<table>
  <tr>
    <th width="33%">1. Encontre uma sessão</th>
    <th width="33%">2. Confira a seleção</th>
    <th width="33%">3. Escolha uma pasta</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/pt/sessions.png" width="250" alt="1. Encontre uma sessão"></td>
    <td align="center"><img src="docs/pt/selection.png" width="250" alt="2. Confira a seleção"></td>
    <td align="center"><img src="docs/pt/folders.png" width="250" alt="3. Escolha uma pasta"></td>
  </tr>
  <tr>
    <td valign="top">Percorra suas capturas, as mais recentes primeiro. <b>Mover</b> leva a sessão inteira.</td>
    <td valign="top">Ou abra a sessão, veja as imagens em tamanho grande e desmarque as que não fazem parte.</td>
    <td valign="top">Escolha uma pasta existente ou digite um novo nome. Se errar, dá para desfazer na hora.</td>
  </tr>
</table>

### Você decide o que conta como pausa

<table>
  <tr>
    <td width="42%" align="center"><img src="docs/pt/slider.gif" width="240" alt="Você decide o que conta como pausa"></td>
    <td>
      A pausa ideal depende do seu jeito de usar. O controle vai de <b>1 minuto a 8 horas</b> e começa em <b>30 minutos</b>. A lista se reagrupa enquanto você arrasta, então o efeito aparece na hora.
      <br><br>
      <b>Pausa mais curta:</b> mais sessões, e menores<br>
      <b>Pausa mais longa:</b> menos sessões, e maiores
    </td>
  </tr>
</table>

### Viaje no tempo

<b>Para cima, o passado; para baixo, hoje.</b> Abra uma imagem e deslize para viajar até capturas semelhantes de outras épocas, inclusive as que você já organizou. Para os lados, você continua percorrendo a sessão. A data está sempre visível, e o gráfico de barras mostra quando as capturas semelhantes foram feitas. Toque nele ou arraste o dedo para saltar.

<p align="center">
  <img src="docs/travel.gif" width="240" alt="Para cima, o passado; para baixo, hoje.">
</p>

Duas capturas são consideradas semelhantes quando vêm <b>do mesmo app</b>. O nome dele é lido do nome do arquivo, por isso é preciso um celular que o grave ali, como um Samsung Galaxy.

### Diário de viagem: sua rota pelo tempo

<b>Siga o fio vermelho.</b> O diário de viagem mostra todas as imagens visitadas e liga suas datas através dos gráficos. Desmarque imagens, filtre por período ou app, adicione todas as de um app e mova a seleção de uma vez.

<p align="center">
  <img src="docs/pt/trail.gif" width="240" alt="Siga o fio vermelho.">
</p>

### Pesquisar por texto

Toque na <b>lupa</b> redonda na lista de sessões e digite uma palavra de que você se lembra em uma captura. A pesquisa tolera pequenos erros de leitura e mostra primeiro os melhores resultados. Toque em um resultado para viajar no tempo a partir dali.

<p align="center">
  <img src="docs/pt/search.gif" width="240" alt="Pesquisar Oslo encontra capturas de várias sessões e pastas, e um toque abre uma delas">
</p>

O reconhecimento de texto vem ativado. Ele lê suas capturas em segundo plano e mostra o progresso em uma notificação, onde você pode pausá-lo. Até ele terminar, os resultados vão ficando mais completos. Ele lê o idioma que você usa no app e, nos idiomas que não usam o alfabeto latino, também o inglês. Depois de mudar o idioma, ele lê todas as capturas de novo. Desativá-lo nas configurações apaga todo o texto reconhecido.

## Recursos

<table>
  <tr>
    <td width="36%" align="center" rowspan="8"><img src="docs/pt/settings.png" width="250" alt="Aparência"></td>
    <td><b>Organização</b><br>Sessões com miniaturas, horário e apps. Mova sessões inteiras ou imagens avulsas para pastas em <code>DCIM</code> e <code>Pictures</code>, com opção de desfazer. Pastas que já têm capturas semelhantes são sugeridas primeiro.</td>
  </tr>
  <tr><td><b>Viagem no tempo</b><br>Capturas semelhantes de todas as sessões e um gráfico de barras ao longo do tempo. Deslize, toque ou arraste para viajar.</td></tr>
  <tr><td><b>Diário de viagem</b><br>Sua rota pelo tempo, desenhada como um fio vermelho. Revise as imagens visitadas, desmarque algumas, filtre por período ou app e mova muitas de uma vez.</td></tr>
  <tr><td><b>Pesquisa</b><br>Toque na lupa para encontrar capturas pelo texto que contêm. O reconhecimento de texto funciona inteiramente no seu celular, lê o idioma que você usa no app e pode ser desativado a qualquer momento.</td></tr>
  <tr><td><b>Aparência</b><br>Tema claro e escuro, cores do papel de parede (a partir do Android 12) ou quatro cores fixas, três tamanhos de miniatura.</td></tr>
  <tr><td><b>Acessibilidade</b><br>Tema de alto contraste, adaptação a fontes grandes (testada em 200%), descrições claras para leitores de tela. O efeito de túnel é desligado se as animações estiverem desativadas no Android.</td></tr>
  <tr><td><b>Idiomas</b><br>Doze idiomas, que podem ser escolhidos no app.</td></tr>
  <tr><td><b>Pouca manutenção</b><br>Sem conta, sem internet, sem anúncios. O app sempre mostra o que está no seu celular. Só o reconhecimento de texto lê capturas novas em segundo plano e guarda o texto delas criptografado em um arquivo dentro do app, com o progresso em uma notificação.</td></tr>
</table>

## Instalação

1. Baixe o APK da [versão mais recente](https://github.com/m41z3/screenshot-organizer-android/releases/latest).
2. Abra o arquivo e permita que seu navegador ou gerenciador de arquivos instale apps. Em celulares Samsung, talvez seja preciso desativar o <b>Auto Blocker</b> (bloqueio automático, nas configurações de segurança) durante a instalação.
3. Inicie o app e permita o acesso a <b>todas</b> as imagens. Se você compartilhar só algumas, faltarão capturas e pastas.

<b>Requisitos:</b> Android 11 ou posterior. O app foi desenvolvido para celulares Samsung Galaxy, cujos nomes de arquivo indicam de qual app veio a captura (`Screenshot_20261215_120500_Chrome.jpg`). Em outros celulares as sessões funcionam do mesmo jeito, mas o nome do app pode faltar. Nesse caso, a viagem no tempo não encontra imagens semelhantes.

## Privacidade

O app <b>não tem permissão de acesso à internet</b>. Ele não consegue enviar nada, e suas imagens ficam no celular. O desenvolvedor não recebe nenhum dado do app. Os detalhes estão na [política de privacidade](PRIVACY.md) (em inglês, [Deutsch](PRIVACY.de.md)).

| Permissão | Finalidade |
| --- | --- |
| Fotos (todas as imagens) | Mostrar capturas e pastas |
| Localização das fotos | Exigida pelo Android para mover imagens sem perguntar toda vez; o app não lê localizações |
| Gerenciamento de mídia (opcional) | Dispensa a confirmação do Android antes de cada movimento |
| Notificações (opcional) | Mostrar o progresso do reconhecimento de texto |

## Transparência

### Por que é gratuito

Criei este app para resolver o meu próprio problema com capturas de tela e o compartilho porque outras pessoas provavelmente passam pelo mesmo. Não há preço, publicidade, link de doação nem rastreamento, e não pretendo ganhar dinheiro com ele. Cuido do app no meu tempo livre, então não espere datas fixas nem suporte garantido. A licença GPL permite que qualquer pessoa continue o projeto por conta própria.

### Por que a GPL

Escolhi a Licença Pública Geral GNU (GPL) para que essa boa vontade não seja explorada. Qualquer pessoa pode usar, estudar, modificar e compartilhar o app. Mas quem distribuir uma versão, modificada ou não, também precisa oferecer o código-fonte e conceder a todos as mesmas liberdades. Cobrar não é proibido, mas ninguém pode transformar o app em um produto fechado e excluir os outros para lucrar com isso.

### Como este app foi criado

Este app foi desenvolvido com IA. As ideias (sessões, viagem no tempo e diário de viagem), as decisões e os testes em um celular real são meus. A maior parte do código, dos testes automáticos, das traduções, das ilustrações e desta documentação foi escrita pelo <b>Claude Opus 5.5</b> (`claude-opus-5-5`), um modelo de IA da Anthropic, seguindo minhas instruções. Os commits citam o modelo como coautor (`Co-Authored-By: Claude Opus 5.5`). O app foi desenvolvido de forma privada antes da publicação, por isso o histórico começa com a primeira versão pública.

**Além do reconhecimento de texto opcional, o app não contém IA.** Para a pesquisa, o mecanismo de código aberto Tesseract lê o texto das suas capturas com uma pequena rede neural, inteiramente no seu celular. Desativá-lo apaga todo o texto reconhecido. As sessões se baseiam só no horário de cada captura, e os nomes dos apps vêm dos nomes dos arquivos. A viagem no tempo compara apenas esses nomes.

### O que foi verificado e o que não foi

- Testes automáticos cobrem agrupamento, viagem no tempo, mover, desfazer, pesquisa de texto, configurações, idiomas e fontes grandes. Eles rodam em um ambiente Android simulado.
- Em aparelhos reais, o app só foi usado até agora em um Samsung Galaxy.
- Ninguém independente revisou o código ainda. Revisões são muito bem-vindas.
- Com exceção do alemão, nenhum texto foi revisado por falantes nativos.

### Verifique seu download

Todas as versões são assinadas com a mesma chave. A impressão digital SHA-256 do certificado é:

```
4f862c0e95e0782d9a8a63b92f9f2edcaa7160ac365ad9324040bee4a99449a3
```

Para comparar, execute `apksigner verify --print-certs` com o APK. A ferramenta faz parte do SDK do Android.

## Bom saber

- <b>Temas misturados:</b> se você pesquisou duas coisas ao mesmo tempo, elas ficam na mesma sessão. Desmarque imagens antes de mover ou tente uma pausa mais curta.
- <b>Pasta de origem:</b> o app lê todas as pastas chamadas `Screenshots`. Imagens movidas para outro lugar não aparecem mais na lista, mas continuam acessíveis pela viagem no tempo.
- <b>Pastas vazias:</b> o Android só informa pastas que contêm imagens. Para usar uma pasta vazia em `DCIM`, digite o nome dela.
- <b>Backup:</b> O app move imagens e não apaga nenhuma. Mesmo assim, faça antes um backup das imagens importantes, pois até um software testado pode ter erros. O uso é sem garantia; veja os detalhes na [licença](LICENSE).

## Desenvolvimento

A estrutura do código, a compilação e os testes estão descritos na [versão em inglês](README.md#development).

### Como ajudar

Relatos de erros, ideias, revisões de código e traduções melhores são bem-vindos, de preferência em inglês ou alemão. Lembre-se de que os relatos são públicos e não anexe capturas privadas. [Abrir um relato](https://github.com/m41z3/screenshot-organizer-android/issues).

## Licença

[GPL-3.0-or-later](LICENSE) © 2026 m41z3

O app também contém bibliotecas do Google, da JetBrains e de outros, além de ícones do Material Icons do Google, tudo sob a licença Apache 2.0. A lista completa está nas configurações do app, em “Licenças”.
