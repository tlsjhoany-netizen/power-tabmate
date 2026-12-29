using InTheHand.Net;
using InTheHand.Net.Bluetooth;
using System.Text;

namespace PowerTabmateReceiver;

internal static class Program
{
    [STAThread]
    private static void Main()
    {
        Console.Title = "Power Tabmate Receiver";
        Console.WriteLine("POWER TABMATE — Receptor Bluetooth");
        Console.WriteLine("Empareja primero tu celular con Windows.");
        Console.WriteLine("Esperando conexión Bluetooth...");

        var listener = new BluetoothListener(BluetoothService.SerialPort);
        listener.Start();

        while (true)
        {
            try
            {
                using var client = listener.AcceptBluetoothClient();
                Console.WriteLine("Celular conectado.");
                using NetworkStream stream = client.GetStream();
                using var reader = new StreamReader(stream, Encoding.UTF8);

                string? line;
                while ((line = reader.ReadLine()) != null)
                {
                    HandleCommand(line.Trim());
                }
                Console.WriteLine("Conexión cerrada. Esperando otra conexión...");
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Error Bluetooth: {ex.Message}");
                Thread.Sleep(1500);
            }
        }
    }

    private static void HandleCommand(string command)
    {
        Console.WriteLine($"Comando: {command}");
        switch (command)
        {
            case "UNDO":
                SendKeys.SendWait("^z");
                break;
            case "REDO":
                SendKeys.SendWait("^y");
                break;
            case "ZOOM_IN":
                SendKeys.SendWait("^{+}");
                break;
            case "ZOOM_OUT":
                SendKeys.SendWait("^-");
                break;
            case "BRUSH":
                SendKeys.SendWait("b");
                break;
            case "ERASER":
                SendKeys.SendWait("e");
                break;
            case "EYEDROPPER":
                SendKeys.SendWait("i");
                break;
            case "HAND":
                SendKeys.SendWait(" ");
                break;
            case "ROTATE":
                // Atajo de rotación configurable en Clip Studio Paint.
                SendKeys.SendWait("r");
                break;
            case "FULLSCREEN":
                // Cambia este atajo si tu configuración de Clip Studio usa otro.
                SendKeys.SendWait("{F11}");
                break;
        }
    }
}
