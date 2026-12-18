# Report

العيب الاول: 
تابع checkout بordersercic 
يقبل بالكميه 0
quantityZero هو الذي اكتشفه 
التصحيح : 
نغير الشرط في checkout من 
quantity < 0  ==> quantity <= 0

العيب الثاني : 
بالقاعدة الخصم يطبق عندما 
subtotal>100 
و داخل التابع applayDiscount بالشرط 
subtotal >= 100

subtotal100 هو الذي اكتشفه 