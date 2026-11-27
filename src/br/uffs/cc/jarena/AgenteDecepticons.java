/**
* Um exemplo de agente que anda aleatoriamente na arena. Esse agente pode ser usado como base
* para a criação de um agente mais esperto. Para mais informações sobre métodos que podem
* ser utilizados, veja a classe Agente.java.
*
* Fernando Bevilacqua <fernando.bevilacqua@uffs.edu.br>
*/
 
/*
  Dupla: Willian Kronhardt Boita e Nicolas Kronhardt Boita
*/

/*
	Se o objeto a estiver à direita: a diferença é 49 pixels.
	Se o objeto a estiver à esquerda: a diferença é -31 pixels.
	Se o objeto a estiver acima: a diferença é -54 pixels.
	Se o objeto a estiver abaixo: a diferença é 26 pixels.
*/
 
package br.uffs.cc.jarena;

import java.util.ArrayList;
import java.util.Arrays;
 
public class AgenteDecepticons extends Agente
{

  // quando divide um agente, ele cria um comandante novo. Enviar mensagens aos companheiros para validar se é um comandante.

	private final int LIMITE_LARGURA_DIREITA = (int)(Constants.LARGURA_TELA * 0.95) - 45;
	private final int LIMITE_LARGURA_ESQUERDA = 27;
	private final int LIMITE_ALTURA_CIMA = 50;
	private final int LIMITE_ALTURA_BAIXO = (int)(Constants.ALTURA_TELA * 0.95) - 22;
  
	private int agenteId;
  private ArrayList<String> agenteIds = new ArrayList<>();
	private boolean posicionou = false;
  private boolean sinalizouId = false;
  private boolean sinalizado = false;

  private boolean comandante;
  private boolean comandanteCentral;
	private boolean soldadoBorda;
  private boolean soldadoDiagonal;
  private boolean recebendoEnergia = false;
  private boolean recebeuSinalEnergia = false;
  private boolean recebeuSinalInimigo = false;
  private boolean recebeuEnergiaEmAlgumMomento = false;
  private boolean emPosicao = false;
  private boolean fugindo = false;
  private int xEnergia = -1;
  private int yEnergia = -1;
  private int xInimigo = -1;
  private int yInimigo = -1;
  private int contadorCombate = 0;
  private int contadorCombateAux = 0;
  private int turnosDesdeConferencia = 0;
  private int contadorConferencia = 0;
 
  public AgenteDecepticons(Integer x, Integer y, Integer energia) {
    super(x, y, energia);
 
	 	if (getX() == 0 && getY() == 0) {
			xEnergia = LIMITE_LARGURA_ESQUERDA;
			yEnergia = LIMITE_ALTURA_CIMA;
			
		} else if (getX() == (int)(Constants.LARGURA_TELA * 0.95) && getY() == 0) {
			xEnergia = LIMITE_LARGURA_DIREITA;
			yEnergia = LIMITE_ALTURA_CIMA;
			
		} else if (getX() == 0 && getY() == (int)(Constants.ALTURA_TELA * 0.95)) {
			xEnergia = LIMITE_LARGURA_ESQUERDA;
			yEnergia = LIMITE_ALTURA_BAIXO;
			
		} else if (getX() == (int)(Constants.LARGURA_TELA * 0.95) && getY() == (int)(Constants.ALTURA_TELA * 0.95)) {
			xEnergia = LIMITE_LARGURA_DIREITA;
			yEnergia = LIMITE_ALTURA_BAIXO;
			
		} else {
			xEnergia = (LIMITE_LARGURA_ESQUERDA + LIMITE_LARGURA_DIREITA) / 2;
			yEnergia = (LIMITE_ALTURA_BAIXO + LIMITE_ALTURA_CIMA) / 2;
		}
  }
  
  public void pensa() {
    if (contadorConferencia > 10) {
      enviaMensagem("[CONFERENCIA] - Enviando mensagem aos aliados!");
      contadorConferencia = 0;
    }

    if (turnosDesdeConferencia > 20) {
      if (fugindo) {
        if (Math.random() > 0.5) {
          moverPara(getX(), getY() + Constants.ENTIDADE_VELOCIDADE);
        } else {
          moverPara(getX() + Constants.ENTIDADE_VELOCIDADE, getY());
        }
      } else {
        para();
      }

      recebeuSinalEnergia = false;
      recebeuSinalInimigo = false;
      recebendoEnergia = false;
      turnosDesdeConferencia++;
      contadorConferencia++;
      if (contadorCombateAux == contadorCombate) {
        fugindo = false;
        contadorCombate = 0;
      }

      contadorCombateAux = contadorCombate;
      return;
    }

    if (!sinalizouId) {
      enviaMensagem("[ID] -" + getId());
      sinalizouId = true;
    }

    if (sinalizouId && !sinalizado) {
      int indice = agenteIds.indexOf(String.valueOf(getId()));
      agenteId = indice;

      if (agenteId == 0 && getId() < 20) {
        comandante = true;
      } else if(agenteId == 1) {
        comandanteCentral = true;
      } else if (agenteId > 1 && agenteId < 6) {
        soldadoBorda = true;
      } else if (agenteId > 6 && agenteId < 10) {
        soldadoDiagonal = true;
      }
      
      sinalizado = true;
    }
 
    if(posicionou) {
      if (contadorCombate <= 3 && comandante && !fugindo) {
        setDirecao(NENHUMA_DIRECAO);
        para();
      }

      if (soldadoDiagonal && !recebendoEnergia) {
        int diferencaCima = getY() - LIMITE_ALTURA_CIMA;
        int diferencaBaixo = getY() - LIMITE_ALTURA_BAIXO;
        int diferencaEsq = getX() - LIMITE_LARGURA_ESQUERDA;
        int diferencaDir = getX() - LIMITE_LARGURA_DIREITA;

        if (Math.abs(diferencaEsq) <= 5 && Math.abs(diferencaCima) <= 5) {
          moverPara(LIMITE_LARGURA_DIREITA, LIMITE_ALTURA_BAIXO);
        } else if (Math.abs(diferencaEsq) <= 5 && Math.abs(diferencaBaixo) <= 5) {
          moverPara(LIMITE_LARGURA_DIREITA, LIMITE_ALTURA_CIMA);
        } else if (Math.abs(diferencaDir) <= 5 && Math.abs(diferencaCima) <= 5) {
          moverPara(LIMITE_LARGURA_ESQUERDA, LIMITE_ALTURA_BAIXO);
        } else if (Math.abs(diferencaDir) <= 5 && Math.abs(diferencaBaixo) <= 5) {
          moverPara(LIMITE_LARGURA_ESQUERDA, LIMITE_ALTURA_CIMA);
        }
      }

      if (comandanteCentral) {
        if (estaNoMeio() || recebeuEnergiaEmAlgumMomento) {
          para();
        } else if (!recebendoEnergia) {
          moverPara((LIMITE_LARGURA_ESQUERDA + LIMITE_LARGURA_DIREITA) / 2, (LIMITE_ALTURA_BAIXO + LIMITE_ALTURA_CIMA) / 2);
        } else {
          para();
        }
      }

      if (fugindo && (comandante || comandanteCentral)) {
        if (Math.random() > 0.5) {
          moverPara(getX(), getY() + Constants.ENTIDADE_VELOCIDADE + 1);
        } else {
          moverPara(getX() + Constants.ENTIDADE_VELOCIDADE + 1, getY());
        }
      }
  
      if (!recebendoEnergia) {
        if (xEnergia != -1 && yEnergia != -1) {
          moverPara(xEnergia, yEnergia);
        } else if(xInimigo != -1 && yInimigo != -1) {
          moverPara(xInimigo, yInimigo);
        }
				
        if ((!comandante && !comandanteCentral) && !recebendoEnergia && !recebeuSinalEnergia && !recebeuSinalInimigo) {
					
					if(!podeMoverPara(getDirecao())) {
						setDirecao(geraDirecaoAleatoria());
					}

          if (!estaNoMeio() && !emPosicao && !soldadoBorda && !soldadoDiagonal) {
						moverPara((LIMITE_LARGURA_ESQUERDA + LIMITE_LARGURA_DIREITA) / 2, (LIMITE_ALTURA_BAIXO + LIMITE_ALTURA_CIMA) / 2);
					} else if (getDirecao() == NENHUMA_DIRECAO) {
            setDirecao(geraDirecaoAleatoria());
          }

					if (getX() > LIMITE_LARGURA_DIREITA) {
						if (Math.random() > 0.5) {
							setDirecao(ESQUERDA);
						} else {
							setDirecao(BAIXO);
						}

					} else if (getX() < LIMITE_LARGURA_ESQUERDA) {
						if (Math.random() > 0.5) {
							setDirecao(DIREITA);
						} else {
							setDirecao(CIMA);
						}

					} if (getY() < LIMITE_ALTURA_CIMA) {
						if (Math.random() > 0.5) {
							setDirecao(BAIXO);
						} else {
							setDirecao(DIREITA);
						}

					} else if (getY() > LIMITE_ALTURA_BAIXO) {
						if (Math.random() > 0.5) {
							setDirecao(CIMA);
						} else {
							setDirecao(ESQUERDA);
						}
					}

				}
      }
    } else {
			moverPara(xEnergia, yEnergia);
		}
 
    recebeuSinalEnergia = false;
    recebeuSinalInimigo = false;
    recebendoEnergia = false;
    turnosDesdeConferencia++;
    contadorConferencia++;

    if (contadorCombateAux == contadorCombate) {
      fugindo = false;
      contadorCombate = 0;
    }

    contadorCombateAux = contadorCombate;
  }
  
  public void recebeuEnergia() {
    // Invocado sempre que o agente recebe energia.
    para();
    setDirecao(NENHUMA_DIRECAO);
    recebendoEnergia = true;
    emPosicao = false;
    if (!comandante && !comandanteCentral) {
      enviaMensagem(getId() + " [ENERGIA] posição: " + getX() + "," + getY());
    }

    if (comandanteCentral) {
      recebeuEnergiaEmAlgumMomento = true;
    }
  }
  
  public void tomouDano(int energiaRestanteInimigo) {
    // Invocado quando o agente está na mesma posição que um agente inimigo
    // e eles estão batalhando (ambos tomam dano).
    
    if (posicionou) {
      contadorCombate++;
      if((comandante || comandanteCentral) && contadorCombate > 3) {
        fugindo = true;
        System.out.println("Comandante sob ataque! " + getEnergia());
        xEnergia = -1;
        yEnergia = -1;
      }
   
      if (!comandante && !comandanteCentral) {
        para();
        setDirecao(NENHUMA_DIRECAO);
        if (podeDividir() && contadorCombate > 3) {
          divide();
        }
        enviaMensagem(getId() + " [INIMIGO] posição: " + getX() + "," + getY());
      }
    }

 
    if ((getEnergia() <= (Constants.ENTIDADE_COMBATE_DANO * 2)
      + (getDirecao() == Agente.NENHUMA_DIRECAO ? Constants.ENTIDADE_ENERGIA_GASTO_VIVER : (Constants.ENTIDADE_ENERGIA_GASTO_ANDAR + Constants.ENTIDADE_ENERGIA_GASTO_VIVER)))
      && (!comandante && !comandanteCentral)  
    ) {
      morre();
    }
  }
  
  public void ganhouCombate() {
    contadorCombate = 0;
    xInimigo = -1;
    yInimigo = -1;
    recebeuSinalInimigo = false;
    // Invocado se estamos batalhando e nosso inimigo morreu.
  }
  
  public void recebeuMensagem(String msg) {
    if (msg.contains("[ENERGIA]") && !recebendoEnergia) {
      String[] posicao = msg.split(":")[1].split(",");
      int x = Integer.parseInt(posicao[0].trim());
      int y = Integer.parseInt(posicao[1].trim());
      int distancia = calcularDistancia(x, y);
      if (distancia <= 20) {
        xEnergia = x;
        yEnergia = y;
        recebeuSinalEnergia = true;
      } else if (!comandante && !comandanteCentral) {
        xEnergia = x;
        yEnergia = y;
        recebeuSinalEnergia = true;
      }
    }

    if (msg.contains("[INIMIGO]")) {
      String[] posicao = msg.split(":")[1].split(",");
      int x = Integer.parseInt(posicao[0].trim());
      int y = Integer.parseInt(posicao[1].trim());
      int distancia = calcularDistancia(x, y);
      if (distancia <= 20) {
        xInimigo = x;
        yInimigo = y;
        recebeuSinalInimigo = true;
      }
    }

    if (msg.contains("[ID]")) {
      agenteIds.addAll(Arrays.asList(msg.split("-")[1]));
    }

    if (msg.contains("[CONFERENCIA]")) {
      turnosDesdeConferencia = 0;
    }
  }
  
  public String getEquipe() {
    // Definimos que o nome da equipe do agente é "Decepticons".
    return "Decepticons";
  }
 
  private void moverPara(int x, int y) {
    int diferencaX = x - getX();
    int diferencaY = y - getY();

    if (xEnergia != -1 && yEnergia != -1) {
      if (Math.abs(diferencaX) <= 5 && Math.abs(diferencaY) <= 5) {
        xEnergia = -1;
        yEnergia = -1;
        setDirecao(NENHUMA_DIRECAO);
        para();
        posicionou = true;
        return;
      }
    }

    if (xInimigo != -1 && yInimigo != -1) {
      if (Math.abs(diferencaX) == 0 && Math.abs(diferencaY) == 0) {
        xInimigo = -1;
        yInimigo = -1;
        setDirecao(NENHUMA_DIRECAO);
        para();
        return;
      }
    }
 
 
    boolean priorizarDirecaoX = agenteId % 2 == 0;
 
    int direcao;
 
    if (Math.abs(diferencaX) <= 5) {
      direcao = diferencaY > 0 ? BAIXO : CIMA;
    } else if (Math.abs(diferencaY) <= 5) {
      direcao = diferencaX > 0 ? DIREITA : ESQUERDA;
    } else if (priorizarDirecaoX) {
      direcao = diferencaX > 0 ? DIREITA : ESQUERDA;
    } else {
      direcao = diferencaY > 0 ? BAIXO : CIMA;
    }

    if (soldadoDiagonal) {
      if (Math.abs(diferencaX) > 5) {
        direcao = diferencaX > 0 ? DIREITA : ESQUERDA;
      } else {
        direcao = diferencaY > 0 ? BAIXO : CIMA;
      }
    } else {
      if (Math.abs(diferencaX) <= 5) {
        direcao = diferencaY > 0 ? BAIXO : CIMA;
      } else if (Math.abs(diferencaY) <= 5) {
        direcao = diferencaX > 0 ? DIREITA : ESQUERDA;
      } else if (priorizarDirecaoX) {
        direcao = diferencaX > 0 ? DIREITA : ESQUERDA;
      } else {
        direcao = diferencaY > 0 ? BAIXO : CIMA;
      }
    }
 
    if (podeMoverPara(direcao)) {
			setDirecao(direcao);
    }
  }

  private int calcularDistancia(int xDestino, int yDestino) {
    int x = Math.abs(getX() - xDestino);
    int y = Math.abs(getY() - yDestino);

    int distancia = x + y;

    return (int) Math.ceil(distancia / ((double) Constants.ENTIDADE_VELOCIDADE));
  }
 
  private boolean estaNoMeio() {
    int meioX = (LIMITE_LARGURA_ESQUERDA + LIMITE_LARGURA_DIREITA) / 2;
    int meioY = (LIMITE_ALTURA_BAIXO + LIMITE_ALTURA_CIMA) / 2;
    if (Math.abs(meioX - getX()) <= 5 && Math.abs(meioY - getY()) <= 5) {
			setDirecao(NENHUMA_DIRECAO);
      emPosicao = true;
      return true;
    }
 
    return false;
  }
}