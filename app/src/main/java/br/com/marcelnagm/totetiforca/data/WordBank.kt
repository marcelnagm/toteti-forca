package br.com.marcelnagm.totetiforca.data

/** Banco offline de palavras para a forca (20 entradas para cada inicial A–Z). */
object WordBank {
    val words: List<String> = listOf(
        // A
        "abacate", "abelha", "abraço", "academia", "açúcar", "adubo", "aventura", "avião", "alegria", "alface",
        "amizade", "anel", "animal", "apito", "aquário", "árvore", "arroz", "artista", "avestruz", "amarelo",
        // B
        "banana", "barco", "barriga", "batata", "beleza", "bicicleta", "bicho", "bola", "boneca", "borboleta",
        "brinco", "brigadeiro", "brilho", "botão", "bússola", "bebê", "biblioteca", "bolacha", "bombeiro", "banheiro",
        // C
        "cachorro", "cabelo", "cabana", "caderno", "cadeira", "café", "caixote", "calçada", "camelo", "camisa",
        "caminho", "caneca", "caneta", "canoa", "canudo", "coração", "corrida", "cortina", "cozinha", "criança",
        // D
        "dado", "dança", "data", "desenho", "dente", "desafio", "diamante", "diário", "dinheiro", "dinossauro",
        "direito", "doce", "domingo", "dragão", "dúvida", "duende", "duro", "dedo", "direção", "dicionário",
        // E
        "elefante", "escola", "escada", "escorpião", "escova", "espelho", "espada", "esporte", "estrela", "estrada",
        "estudante", "estudo", "equipe", "ervilha", "energia", "envelope", "estação", "evento", "exército", "eclipse",
        // F
        "fada", "faca", "família", "farol", "fazenda", "feijão", "felicidade", "festa", "figura", "filme",
        "fio", "folha", "foguete", "formiga", "foto", "fração", "fruta", "futebol", "faixa", "flauta",
        // G
        "gato", "gaveta", "geladeira", "gelo", "girafa", "giz", "gola", "golfinho", "gorila", "gorro",
        "gota", "grama", "grilo", "guitarra", "gude", "guloseima", "guerra", "guia", "guindaste", "garagem",
        // H
        "helicóptero", "herói", "hiena", "história", "homem", "hospital", "hotel", "humor", "harpa", "hortelã",
        "hóspede", "horizonte", "habilidade", "horta", "hino", "hipopótamo", "hambúrguer", "hábito", "hectare", "higiene",
        // I
        "ilha", "ímã", "igreja", "iglu", "imagem", "imposto", "infância", "inseto", "instrumento", "inverno",
        "iogurte", "irmão", "ideia", "idioma", "índio", "indústria", "internet", "ingresso", "intervalo", "isca",
        // J
        "janela", "jantar", "jarra", "jardim", "javali", "jegue", "jeito", "joaninha", "jornal", "jovem",
        "juiz", "julho", "jogo", "jornada", "joelho", "jipe", "joia", "jumento", "jaleco", "jabuti",
        // K — empréstimos e termos conhecidos
        "kebab", "ketchup", "kibe", "kibutz", "kimono", "kindle", "kit", "kitnet", "kiwi", "koala",
        "krill", "kung fu", "karaokê", "kart", "kartódromo", "karma", "kayak", "kamikaze", "kefir", "kilt",
        // L
        "lápis", "lagarto", "laranja", "leão", "leite", "leque", "letra", "livro", "limão", "linha",
        "língua", "lobo", "loja", "lua", "luz", "luva", "lanterna", "lagoa", "lavoura", "labirinto",
        // M
        "macaco", "maçã", "mala", "mamãe", "mamífero", "manga", "mapa", "mar", "mesa", "melancia",
        "menino", "mercado", "mochila", "moeda", "morango", "mosquito", "música", "muro", "montanha", "martelo",
        // N
        "navio", "nariz", "natureza", "nabo", "nadador", "Natal", "neblina", "negócio", "nervo", "ninho",
        "noite", "nome", "novela", "nuvem", "número", "núcleo", "natação", "notícia", "naveta", "notebook",
        // O
        "objeto", "oceano", "ocelote", "oficina", "oferta", "óleo", "ombro", "onda", "onça", "orquestra",
        "origem", "ouro", "outono", "ouvido", "orgulho", "octógono", "ovelha", "olho", "ônibus", "ostra",
        // P
        "pato", "panela", "papel", "parque", "parede", "passarinho", "pedra", "peixe", "pente", "pessoa",
        "piano", "pião", "pijama", "pintura", "pipoca", "pirata", "planta", "prato", "praia", "professor",
        // Q
        "quadro", "quadrado", "quadrilha", "quati", "quatro", "quarto", "quarentena", "quase", "quebra", "quebra-cabeça",
        "queixo", "queijo", "quem", "querido", "quermesse", "querosene", "questão", "quilograma", "quilômetro", "quiosque",
        // R
        "rato", "rainha", "ramo", "raposa", "ratoeira", "rede", "relógio", "remédio", "rei", "reino",
        "rio", "robô", "roda", "rosa", "roupa", "rua", "rugido", "rabanete", "receita", "raquete",
        // S
        "sapato", "sapo", "sala", "salada", "sandália", "sanduíche", "semente", "sereia", "sofá", "sol",
        "sorvete", "surpresa", "suco", "suor", "sabonete", "sabiá", "sacola", "serrote", "sino", "sombra",
        // T
        "tatu", "tapete", "tartaruga", "telefone", "televisão", "telhado", "tesoura", "tigre", "time", "tomate",
        "torneira", "torre", "trabalho", "trânsito", "trem", "trator", "travesseiro", "tucano", "túnel", "tambor",
        // U
        "uva", "urso", "uniforme", "unha", "universo", "universidade", "urubu", "unidade", "união", "uísque",
        "umidade", "urina", "utilidade", "utensílio", "ultrassom", "ultravioleta", "unguento", "usado", "urbano", "usina",
        // V
        "vaca", "vaga-lume", "vassoura", "vaso", "vela", "velhice", "vento", "verão", "vestido", "viagem",
        "vidro", "violão", "vila", "vinte", "violino", "vitória", "vizinho", "vulcão", "vagão", "vacina",
        // W — empréstimos e termos de tecnologia/cultura
        "waffle", "walkie-talkie", "walkman", "wasabi", "watt", "web", "webcam", "webdesign", "website", "western",
        "wi-fi", "wind surf", "windsurfista", "wok", "wolverine", "workshop", "workflow", "whisky", "whiskey", "wushu",
        // X
        "xadrez", "xale", "xampu", "xarope", "xaréu", "xaxim", "xeque", "xerife", "xerox", "xícara",
        "xilema", "xilofone", "xingar", "xodó", "xote", "xucro", "xenônio", "xisto", "xilografia", "xilogravura",
        // Y — empréstimos, nomes de alimentos e termos usados no Brasil
        "yacon", "yak", "yakisoba", "yang", "yankee", "yard", "yin", "ylangue", "yoga", "yogi",
        "yorkshire", "youtuber", "youtube", "yuan", "yuppie", "yuppies", "yakuza", "yen", "yucca", "yeti",
        // Z
        "zabumba", "zagueiro", "zanga", "zangado", "zanzar", "zapear", "zebra", "zebu", "zelador", "zelo",
        "zero", "zíper", "zinco", "zodíaco", "zoológico", "zorra", "zumbi", "zurrar", "zumbido", "zaga"
    )
}
