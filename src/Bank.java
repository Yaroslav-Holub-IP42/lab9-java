/** Банк з потокобезпечним переказом коштів між рахунками. */
public class Bank {

    /**
     * Переказ коштів. На час переказу обидва рахунки блокуються.
     * Щоб уникнути deadlock, рахунки завжди блокуються в одному порядку: спочатку той, у якого менший id.
     *
     * @return true, якщо переказ виконано; false, якщо на рахунку недостатньо коштів
     */
    public boolean transfer(Account from, Account to, int amount) {
        if (from == to) {
            return false;
        }
        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;

        synchronized (first) {
            synchronized (second) {
                if (from.getBalance() < amount) {
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            }
        }
    }
}
