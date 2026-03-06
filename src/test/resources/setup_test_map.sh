mkdir test_map
cd test_map
mkdir -- -2 -1 0 1 2 3 4 5
cd -- -2
cp  -- ../1.png "-2.png" ; cp  -- ../1.png "-1.png" ; cp  -- ../1.png "0.png" ; cp  -- ../1.png "1.png"
cd ..
cd -- -1
cp  -- ../1.png "-2.png" ; cp  -- ../2.png "-1.png" ; cp  -- ../1.png "0.png" ; cp  -- ../1.png "1.png"
cd ..
cd 0
cp  -- ../1.png "-2.png" ; cp  -- ../1.png "-1.png" ; cp  -- ../1.png "0.png" ; cp  -- ../1.png "1.png"
cd ..
cd 1
cp  -- ../1.png "-2.png" ; cp  -- ../1.png "-1.png" ; cp  -- ../3a.png "0.png" ; cp  -- ../3c.png "1.png"
cd ..
cd 2
cp  -- ../1.png "-2.png" ; cp  -- ../1.png "-1.png" ; cp  -- ../3b.png "0.png" ; cp  -- ../3d.png "1.png"
cd ..
cd 3
cp  -- ../1.png "-2.png" ; cp  -- ../3a-2.png "-1.png" ; cp  -- ../3c.png "0.png" ; cp  -- ../1.png "1.png"
cd ..
cd 4
cp  -- ../1.png "-2.png" ; cp  -- ../3b.png "-1.png" ; cp  -- ../3d.png "0.png" ; cp  -- ../1.png "1.png"
cd ..
cd 5
cp  -- ../1.png "-2.png" ; cp  -- ../1.png "-1.png" ; cp  -- ../1.png "0.png" ; cp  -- ../1.png "1.png"
cd ..

