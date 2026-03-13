/***************************Contador********************************** */

function limitarCaracteresInput(input, maxLength) {
  if (input.value.length > maxLength) {
    input.value = input.value.substring(0, maxLength);
  }
  let contador = document.getElementById(input.id + "-contador");
  if (contador) {
    contador.textContent = input.value.length + "/" + maxLength + " caracteres";
  }
}





