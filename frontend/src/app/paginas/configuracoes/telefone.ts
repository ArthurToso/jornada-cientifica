/**
 * Mascara e validacao do telefone de WhatsApp brasileiro (RF83), sem biblioteca.
 *
 * A regra de verdade mora no backend (TelefoneWhatsapp); aqui ela se repete so para a
 * tela mostrar o numero formatado enquanto o professor digita e nao deixar enviar um
 * numero que o servidor vai recusar. O servidor continua sendo quem decide.
 */

/** O prefixo que a mascara sempre mostra. Nao e digitado pelo professor. */
const PREFIXO = '+55';

/**
 * Os digitos nacionais (DDD + numero), no maximo 11, a partir do que esta no campo.
 *
 * O "+55" da propria mascara sai antes de contar os digitos: sem isso, o 55 do prefixo
 * seria lido como DDD a cada tecla. Um numero colado com o 55 na frente (12 ou 13
 * digitos) tambem perde o 55.
 */
export function digitosNacionais(texto: string): string {
  let semPrefixo = texto.trim();
  if (semPrefixo.startsWith(PREFIXO)) {
    semPrefixo = semPrefixo.slice(PREFIXO.length);
  }
  let digitos = semPrefixo.replace(/\D/g, '');
  if (digitos.startsWith('55') && digitos.length > 11) {
    digitos = digitos.slice(2);
  }
  return digitos.slice(0, 11);
}

/**
 * Formata aos poucos, enquanto se digita: "4" vira "+55 (4", "41999" vira
 * "+55 (41) 999", e o numero completo vira "+55 (41) 99999-8888" (ou "+55 (41)
 * 3333-4444" no fixo). Campo vazio continua vazio.
 */
export function mascararTelefone(texto: string): string {
  const digitos = digitosNacionais(texto);
  if (digitos.length === 0) {
    return '';
  }
  const ddd = digitos.slice(0, 2);
  const numero = digitos.slice(2);

  let resultado = `${PREFIXO} (${ddd}`;
  if (digitos.length < 2) {
    return resultado;
  }
  resultado += ') ';
  if (numero.length <= 4) {
    return resultado + numero;
  }
  // Celular (9 digitos) separa 5 + 4; fixo (8 digitos) separa 4 + 4.
  let tamanhoDoComeco = 4;
  if (numero.length > 8) {
    tamanhoDoComeco = 5;
  }
  return resultado + numero.slice(0, tamanhoDoComeco) + '-' + numero.slice(tamanhoDoComeco);
}

/** A mesma regra do backend: DDD sem zero, 8 ou 9 digitos, e celular comecando com 9. */
export function telefoneValido(texto: string): boolean {
  const digitos = digitosNacionais(texto);
  if (digitos.length !== 10 && digitos.length !== 11) {
    return false;
  }
  if (digitos[0] === '0' || digitos[1] === '0') {
    return false;
  }
  if (digitos.length === 11 && digitos[2] !== '9') {
    return false;
  }
  return true;
}
