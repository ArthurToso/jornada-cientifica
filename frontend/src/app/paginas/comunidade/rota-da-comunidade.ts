import { Papel } from '../../nucleo/modelos';

/**
 * O forum mora em /aluno/comunidade e em /professor/comunidade (o guard de papel e o da
 * rota-mae, app.routes.ts). As tres telas da Comunidade precisam montar links absolutos
 * para a lista, a nova postagem e a postagem aberta, por isso o prefixo sai daqui.
 */
export function rotaDaComunidade(papel: Papel | null): string {
  if (papel === 'PROFESSOR') {
    return '/professor/comunidade';
  }
  return '/aluno/comunidade';
}
